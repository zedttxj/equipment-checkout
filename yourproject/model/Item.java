package yourproject.model;

public class Item {
    private int id;
    private String name;
    private String description;

    public Item() {
    }

    public Item(String name, String description) {
        this(0, name, description);
    }

    public Item(int id, String name, String description) {
        this.id = id;
        setName(name);
        setDescription(description);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return name;
    }
}
```[cite: 1, 7, 8, 9, 13, 17, 18, 21]