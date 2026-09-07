package com.guacadmin.model;

public class PageDefinition {
    private String key;
    private String label;
    private String section;
    private String route;
    private int sortOrder;
    private boolean active;

    public PageDefinition() {}

    public PageDefinition(String key, String label, String section, String route, int sortOrder, boolean active) {
        this.key = key;
        this.label = label;
        this.section = section;
        this.route = route;
        this.sortOrder = sortOrder;
        this.active = active;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
