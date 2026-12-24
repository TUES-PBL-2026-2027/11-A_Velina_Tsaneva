package bg.tues.schoolhub.model;

public abstract class Person implements Identifiable {

    private final Integer id;
    private final String firstName;
    private final String lastName;

    protected Person(Integer id, String firstName, String lastName) {
        this.id = id;
        this.firstName = TextValidator.requireText(firstName, "Име");
        this.lastName = TextValidator.requireText(lastName, "Фамилия");
    }

    @Override
    public Integer getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}
