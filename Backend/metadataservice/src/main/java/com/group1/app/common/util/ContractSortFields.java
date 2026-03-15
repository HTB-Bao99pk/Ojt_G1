package com.group1.app.common.util;

import java.util.Map;

public final class ContractSortFields {

    private ContractSortFields(){}

    public static final Map<String,String> FIELDS = Map.of(
            "contractid","id",
            "contractnumber","contractNumber",
            "franchiseid","franchise.id",
            "franchisecode","franchise.franchiseCode",
            "status","status",
            "startdate","startDate",
            "enddate","endDate",
            "createdby","createdBy",
            "createdat","createdAt"
    );

}
