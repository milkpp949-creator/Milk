package com.milkplant.util;

public class SupabaseConfig {

    public static final String SUPABASE_URL = "https://kgswqesrloxskndifrpd.supabase.co";
    public static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imtnc3dxZXNybG94c2tuZGlmcnBkIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODIyMjUzMzIsImV4cCI6MjA5NzgwMTMzMn0.QzYsUV5DOUTQEDjkD9Go38sZhAMRJgSI6gcrO-nvFY8";

    public static final String REST_URL = SUPABASE_URL + "/rest/v1";
    public static final String AUTH_URL = SUPABASE_URL + "/auth/v1";

    private SupabaseConfig() {


    }
}
