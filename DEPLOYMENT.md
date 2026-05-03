# Guacamole Admin Platform – Deployment Guide

## Overview

This is a Jakarta EE 10 web application packaged as a `.war` file.  
It runs on **Apache Tomcat 10.1+** (required for Jakarta EE 10 / Servlet 6.0).  
It connects to the **same MySQL/MariaDB database** used by Apache Guacamole.

---

## Prerequisites

| Tool             | Version Required |
|------------------|-----------------|
| Java (JDK)       | 17+             |
| Maven            | 3.8+            |
| Apache Tomcat    | 10.1+           |
| MySQL / MariaDB  | 8.0+ / 10.6+    |
| Apache Guacamole | Already running |

---

## Project Structure

```
guacadmin/
├── pom.xml
├── database/
│   └── schema.sql               ← Admin platform tables + views
├── docker/
│   └── docker-compose.yml       ← Full stack Docker deployment
├── src/
│   ├── main/
│   │   ├── java/com/guacadmin/
│   │   │   ├── config/          ← DatabaseConfig, ServiceLocator, AppConfig
│   │   │   ├── controller/      ← Servlets (LoginServlet, DashboardServlet, etc.)
│   │   │   ├── dao/             ← DAO interfaces
│   │   │   ├── dao/impl/        ← JDBC DAO implementations
│   │   │   ├── dto/             ← Data Transfer Objects
│   │   │   ├── exception/       ← AppException, GlobalExceptionHandler
│   │   │   ├── filter/          ← AuthenticationFilter, IpRestrictionFilter, AuditFilter
│   │   │   ├── model/           ← POJOs: AppUser, GuacamoleUser, etc.
│   │   │   └── service/         ← Service interfaces + implementations
│   │   ├── resources/
│   │   │   └── logback.xml      ← Logging configuration
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── web.xml      ← Servlet descriptor
│   │       │   └── views/       ← JSP templates
│   │       ├── css/style.css
│   │       └── js/app.js
│   └── test/                    ← JUnit 5 + Mockito unit tests
└── DEPLOYMENT.md
```

---

## Step 1 – Database Setup

### 1a. Ensure Guacamole schema exists

The admin platform reads directly from Guacamole tables:
- `guacamole_entity`
- `guacamole_user`
- `guacamole_connection`
- `guacamole_connection_history`

If Guacamole is not yet set up, run the official schema first:
```bash
# Download the official schema
curl -o guacamole-schema.sql \
  https://raw.githubusercontent.com/apache/guacamole-client/master/extensions/guacamole-auth-jdbc/modules/guacamole-auth-jdbc-mysql/schema/001-create-schema.sql

mysql -u root -p guacamole_db < guacamole-schema.sql
```

### 1b. Run the admin platform schema

```bash
mysql -u root -p guacamole_db < database/schema.sql
```

This creates:
- `app_user` – admin platform user accounts
- `admin_audit_log` – audit trail table
- Several useful views over the Guacamole tables

### 1c. Set the default admin password

The schema inserts a placeholder admin user. Update the password hash:

```bash
# Generate a BCrypt hash for your chosen password (Java BCrypt cost 12):
# You can use htpasswd, online tools, or run the PasswordHasher in a quick main class.

# Then update:
mysql -u root -p guacamole_db \
  -e "UPDATE app_user SET password_hash='<YOUR_BCRYPT_HASH>' WHERE username='admin';"
```

**Default credentials (MUST be changed before production):**
- Username: `admin`
- Password: `Admin@12345`

---

## Step 2 – Build the WAR

```bash
cd guacadmin/
mvn clean package -DskipTests
# Output: target/guacadmin.war
```

To build and run tests:
```bash
mvn clean package
```

---

## Step 3 – Deploy to Tomcat

### Option A: Copy WAR directly

```bash
cp target/guacadmin.war $TOMCAT_HOME/webapps/guacadmin.war
```

Tomcat will auto-deploy it to `/guacadmin` context.

### Option B: Use Tomcat Manager

Upload `target/guacadmin.war` through the Tomcat Web Application Manager at `http://localhost:8080/manager`.

---

## Step 4 – Configure Environment Variables

The application reads configuration from environment variables (or falls back to `web.xml` defaults).

Set these before starting Tomcat:

```bash
export DB_URL="jdbc:mysql://localhost:3306/guacamole_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
export DB_USER="guacamole_user"
export DB_PASSWORD="your_database_password"

export SMTP_HOST="smtp.gmail.com"
export SMTP_PORT="587"
export MAIL_USER="your-email@gmail.com"
export MAIL_PASS="your-app-password"

export APP_BASE_URL="http://your-server:8080/guacadmin"
export LOG_PATH="/var/log/guacadmin"
```

Or set them in `$TOMCAT_HOME/bin/setenv.sh`:
```bash
#!/bin/bash
export DB_URL="jdbc:mysql://localhost:3306/guacamole_db?useSSL=false&serverTimezone=UTC"
export DB_USER="guacamole_user"
export DB_PASSWORD="securepassword"
# ... etc
```

---

## Step 5 – Start Tomcat

```bash
$TOMCAT_HOME/bin/startup.sh
```

Access the application at: **http://localhost:8080/guacadmin**

---

## Docker Deployment (Alternative)

```bash
cd guacadmin/

# 1. Build the WAR first
mvn clean package -DskipTests

# 2. Copy docker-compose to root
cp docker/docker-compose.yml .

# 3. Create a .env file
cat > .env <<EOF
MYSQL_ROOT_PASSWORD=rootpass
DB_PASSWORD=guacamole_pass
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
MAIL_USER=admin@example.com
MAIL_PASS=changeme
APP_BASE_URL=http://localhost:8080/guacadmin
EOF

# 4. Download the Guacamole schema into ./database/guacamole-schema/
mkdir -p database/guacamole-schema
curl -o database/guacamole-schema/001-create-schema.sql \
  https://raw.githubusercontent.com/apache/guacamole-client/master/extensions/guacamole-auth-jdbc/modules/guacamole-auth-jdbc-mysql/schema/001-create-schema.sql

# 5. Start all services
docker compose up -d

# 6. Check logs
docker logs guacadmin-app -f
```

Services:
| Service         | URL                              |
|-----------------|----------------------------------|
| Admin Platform  | http://localhost:8080/guacadmin  |
| Guacamole       | http://localhost:8888/guacamole  |
| MySQL           | localhost:3306                   |

---

## Import into a Local IDE

### IntelliJ IDEA

1. **File → Open** → select the `guacadmin/` directory  
2. Maven will auto-import the `pom.xml`  
3. Configure a Tomcat run configuration:
   - **Run → Edit Configurations → + → Tomcat Server → Local**
   - Set Tomcat Home to your local Tomcat 10.1 installation
   - Deployment tab → Add artifact → `guacadmin:war exploded`
   - Application context: `/guacadmin`
4. Set environment variables in the run configuration under **Environment Variables**
5. Run the Tomcat server

### Eclipse / Spring Tools Suite

1. **File → Import → Maven → Existing Maven Projects** → select `guacadmin/`
2. Right-click project → **Run As → Run on Server**
3. Select Tomcat 10.1 server
4. Add environment variables via **Run Configurations → Environment**

### VS Code

1. Install extensions: **Extension Pack for Java**, **Tomcat for Java**
2. Open the `guacadmin/` folder
3. Maven sidebar → Lifecycle → `package`
4. Tomcat Servers sidebar → Add Server → point to Tomcat 10.1 home
5. Right-click the WAR → Deploy to server

---

## URL Reference

| URL                                        | Description               |
|--------------------------------------------|---------------------------|
| `/guacadmin/login`                         | Login page                |
| `/guacadmin/admin/dashboard`               | Main dashboard            |
| `/guacadmin/admin/users`                   | User management           |
| `/guacadmin/admin/reports/sessions/active` | Active sessions           |
| `/guacadmin/admin/reports/sessions/historical` | Historical logs       |
| `/guacadmin/admin/reports/users/top`       | Top users                 |
| `/guacadmin/admin/reports/connections/top` | Top connections           |
| `/guacadmin/admin/reports/security/after-hours` | After-hours access  |
| `/guacadmin/admin/reports/security/suspicious` | Suspicious activity  |
| `/guacadmin/admin/audit`                   | Audit log                 |
| `/guacadmin/api/reports/dashboard`         | JSON API: dashboard stats |
| `/guacadmin/api/reports/sessions/active`   | JSON API: active sessions |

---

## Logs

| Log File                         | Contents                            |
|----------------------------------|-------------------------------------|
| `/var/log/guacadmin/application.log` | General app logs (JSON, ELK-ready) |
| `/var/log/guacadmin/audit.log`   | All audit events                   |
| `$TOMCAT_HOME/logs/catalina.out` | Tomcat stdout / startup errors     |

---

## Security Hardening Checklist

- [ ] Change the default `admin` password immediately after first login
- [ ] Set a strong `DB_PASSWORD` (never use the default)
- [ ] Configure `ALLOWED_IP_RANGES` in `web.xml` to restrict admin access by IP
- [ ] Enable HTTPS: configure an SSL certificate in Tomcat or put a reverse proxy (nginx) in front
- [ ] Set `<secure>true</secure>` in the session cookie config in `web.xml` when using HTTPS
- [ ] Rotate BCrypt cost factor if running on newer hardware (consider 13 or 14)
- [ ] Set up log rotation and retention policies for audit logs
- [ ] Review `auth.maxFailedAttempts` and `auth.lockDurationMinutes` to match your policy

---

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `DataSource not initialized` | Check `AppContextListener` startup logs; verify DB env vars are set |
| `Access denied for user` (MySQL) | Ensure the MySQL user has `SELECT`, `INSERT`, `UPDATE`, `DELETE` on `guacamole_db` |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | The WAR includes the driver; verify no conflict with Tomcat lib |
| Login redirect loop | Clear browser cookies; check session configuration in `web.xml` |
| Emails not sending | Verify SMTP credentials; check firewall allows outbound port 587 |
| `NoClassDefFoundError` for Jakarta classes | Confirm you are using **Tomcat 10.1**, not Tomcat 9 (which uses `javax.*`) |
