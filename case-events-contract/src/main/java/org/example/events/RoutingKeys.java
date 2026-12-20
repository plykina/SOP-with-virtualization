package org.example.events;

public final class RoutingKeys {

    private RoutingKeys() {}

    public static final String EXCHANGE = "cases.events";

    public static final String CASE_CREATED = "case.created";
    public static final String CASE_UPDATED = "case.updated";
    public static final String CASE_DELETED = "case.deleted";
    public static final String CASE_ENRICHED = "case.enriched";

    public static final String USER_CREATED = "user.created";
    public static final String USER_UPDATED = "user.updated";
    public static final String USER_DELETED = "user.deleted";

    public static final String ACCESS_REQUESTED = "access.requested";
    public static final String ACCESS_GRANTED   = "access.granted";
    public static final String ACCESS_DENIED    = "access.denied";

    public static final String ALL_CASE_EVENTS = "case.*";
    public static final String ALL_USER_EVENTS = "user.*";
    public static final String ALL_EVENTS = "#";
}
