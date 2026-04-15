package com.example.bootcamp.infrastructure.entrypoints.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Constants {

    public static final String NAME = "name";
    public static final String CAPABILITY_COUNT_ = "capabilitycount";

    public static final String PARAM_PAGE = "page";
    public static final String PARAM_SIZE = "size";
    public static final String PARAM_SORT_BY = "sortBy";
    public static final String PARAM_DIRECTION = "direction";
    public static final String PARAM_IDS = "ids";


    public static final String DEFAULT_PAGE = "0";
    public static final String DEFAULT_SIZE = "10";
    public static final String DEFAULT_SORT_BY = "name";
    public static final String DEFAULT_DIRECTION = "asc";

    public static final String DIRECTION_ASC = "asc";
    public static final String DIRECTION_DESC = "desc";


    public static final String IDS_SEPARATOR = ",";

    public static final int DEFAULT_TECHNOLOGY_COUNT = 0;
    public static final int FIRST_PAGE_INDEX = 0;
    public static final int LAST_PAGE_OFFSET = 1;
}
