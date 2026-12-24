package bg.tues.schoolhub.model;

public abstract class NamedEntity implements Identifiable {

    private final Integer id;
    private final String name;

    protected NamedEntity(Integer id, String name) {
        this.id = id;
        this.name = TextValidator.requireText(name, "Име");
    }

    @Override
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
