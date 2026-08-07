package com.onnorokom.asms.constant;

public class APIRouteList {

    // auth
    public static final String AUTH_BASE = "/api/auth";
    public static final String AUTH_LOGIN = "/login";

    // users (admin managed)
    public static final String USER_BASE = "/api/users";
    public static final String USER_LIST = "";
    public static final String USER_BY_ID = "/{id}";
    public static final String USER_SAVE = "";
    public static final String USER_UPDATE = "/{id}";
    public static final String USER_DELETE = "/{id}";

    // classes (admin managed)
    public static final String CLASS_BASE = "/api/classes";
    public static final String CLASS_LIST = "";
    public static final String CLASS_SAVE = "";

    // subjects (admin managed)
    public static final String SUBJECT_BASE = "/api/subjects";
    public static final String SUBJECT_LIST = "";
    public static final String SUBJECT_SAVE = "";

    // teacher <-> subject assignments
    public static final String TEACHER_ASSIGNMENT_BASE = "/api/teacher-assignments";
    public static final String TEACHER_ASSIGNMENT_LIST = "";
    public static final String TEACHER_ASSIGNMENT_SAVE = "";

    // assignments
    public static final String ASSIGNMENT_BASE = "/api/assignments";
    public static final String ASSIGNMENT_LIST = "";
    public static final String ASSIGNMENT_SAVE = "";
    public static final String ASSIGNMENT_BY_ID = "/{id}";
    public static final String ASSIGNMENT_UPDATE = "/{id}";
    public static final String ASSIGNMENT_DELETE = "/{id}";

    // submissions
    public static final String SUBMISSION_BASE = "/api";
    public static final String SUBMISSION_SAVE = "/submissions";
    public static final String SUBMISSION_UPDATE_ANSWER = "/submissions/{id}/answer";
    public static final String SUBMISSION_GRADE = "/submissions/{id}/grade";
    public static final String SUBMISSION_UPDATE_STATUS = "/submissions/{id}/status";
    public static final String SUBMISSION_LIST_FOR_ASSIGNMENT = "/assignments/{assignmentId}/submissions";
    public static final String SUBMISSION_LIST_MINE = "/submissions/mine";

    private APIRouteList() {
    }
}
