package com.guacadmin.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

/**
 * Optional IP-based access restriction.
 * Configured via web.xml init-param 'allowedIpRanges' as comma-separated CIDR blocks.
 * Default is 0.0.0.0/0 (all allowed).
 */
public class IpRestrictionFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(IpRestrictionFilter.class);
    private List<String> allowedRanges = new ArrayList<>();
    private boolean restrictionEnabled = false;

    @Override
    public void init(FilterConfig filterConfig) {
        String rangeConfig = filterConfig.getInitParameter("allowedIpRanges");
        if (rangeConfig == null || rangeConfig.isBlank() || rangeConfig.equals("0.0.0.0/0")) {
            restrictionEnabled = false;
            return;
        }
        restrictionEnabled = true;
        for (String range : rangeConfig.split(",")) {
            allowedRanges.add(range.trim());
        }
        log.info("IP restriction enabled. Allowed ranges: {}", allowedRanges);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (!restrictionEnabled) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String clientIp = getClientIp(req);

        if (!isAllowed(clientIp)) {
            log.warn("Blocked request from IP: {} to path: {}", clientIp, req.getServletPath());
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied from your IP address");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isAllowed(String clientIp) {
        for (String range : allowedRanges) {
            if (matchesCidr(clientIp, range)) return true;
        }
        return false;
    }

    private boolean matchesCidr(String ip, String cidr) {
        try {
            if (!cidr.contains("/")) return ip.equals(cidr);
            String[] parts = cidr.split("/");
            int prefix = Integer.parseInt(parts[1]);
            byte[] cidrBytes = InetAddress.getByName(parts[0]).getAddress();
            byte[] ipBytes = InetAddress.getByName(ip).getAddress();
            if (cidrBytes.length != ipBytes.length) return false;
            int fullBytes = prefix / 8;
            int remainder = prefix % 8;
            for (int i = 0; i < fullBytes; i++) {
                if (cidrBytes[i] != ipBytes[i]) return false;
            }
            if (remainder > 0) {
                int mask = 0xFF << (8 - remainder) & 0xFF;
                return (cidrBytes[fullBytes] & mask) == (ipBytes[fullBytes] & mask);
            }
            return true;
        } catch (Exception e) {
            log.warn("IP CIDR check failed for ip={}, cidr={}: {}", ip, cidr, e.getMessage());
            return false;
        }
    }

    private String getClientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        String xrip = req.getHeader("X-Real-IP");
        if (xrip != null && !xrip.isBlank()) return xrip;
        return req.getRemoteAddr();
    }
}
