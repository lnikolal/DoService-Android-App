package rs.nikola.doservice.model;

public class LookupItem {
    public Long id;
    public String name;

    public LookupItem(Long id, String name) {
        this.id = id;
        this.name = name;
    }
    public Long getId() { return id; }
    public String getName() { return name; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return name;
    }
}
