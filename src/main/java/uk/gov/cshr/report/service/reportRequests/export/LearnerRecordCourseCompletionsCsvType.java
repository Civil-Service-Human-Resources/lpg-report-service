package uk.gov.cshr.report.service.reportRequests.export;

public class LearnerRecordCourseCompletionsCsvType implements ICsvConfig {
    @Override
    public String[] getColumns() {
        return new String[]{
                "email",
                "uid",
                "courseId",
                "courseTitle",
                "completionTimestamp",
                "organisationId",
                "organisationName",
                "professionId",
                "professionName",
                "gradeId",
                "gradeName"
        };
    }

    @Override
    public String[] getFieldColumns() {
        String[] columns = getColumns();
        columns[0] = "userEmail";
        columns[1] = "userId";
        columns[4] = "eventTimestamp";
        return columns;
    }
}
