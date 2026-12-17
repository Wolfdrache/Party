package com.wolfdrache.serverapi.reports;

public record ReportCategory(String name) {
    public ReportCategory(String name) {
        this.name = name.replace(" ", "_").toLowerCase();
    }
}
