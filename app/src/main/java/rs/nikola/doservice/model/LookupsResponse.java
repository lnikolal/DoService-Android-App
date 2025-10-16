package rs.nikola.doservice.model;

import java.util.List;

public class LookupsResponse {
    private List<LookupItem> technicians;
    private List<LookupItem> serviceTypes;
    private List<LookupItem> statuses;

    public List<LookupItem> getTechnicians() {
        return technicians;
    }

    public void setTechnicians(List<LookupItem> technicians) {
        this.technicians = technicians;
    }

    public List<LookupItem> getServiceTypes() {
        return serviceTypes;
    }

    public void setServiceTypes(List<LookupItem> serviceTypes) {
        this.serviceTypes = serviceTypes;
    }

    public List<LookupItem> getStatuses() {
        return statuses;
    }

    public void setStatuses(List<LookupItem> statuses) {
        this.statuses = statuses;
    }
}

