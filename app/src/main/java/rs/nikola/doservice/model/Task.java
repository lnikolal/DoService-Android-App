package rs.nikola.doservice.model;

import java.util.List;

public class Task {
    public Long id;
    public String clientName;
    public String clientContact;
    public String clientAddress;
    public Long serviceTypeId;
    public String serviceTypeName;
    public Long taskStatusId;
    public String taskStatusName;
    public String assignedDate;
    public String completionDate;
    public String description;
    public String createdAt;
    public String updatedAt;
    public List<Long> technicianIds;
    public List<String> technicianNames;
    public List<Long> taskFileIds;
    public List<String> taskFileUrls;

}
