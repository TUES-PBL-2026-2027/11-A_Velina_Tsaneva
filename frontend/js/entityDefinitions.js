const nameField = { name: "name", label: "Име", type: "text" };
const firstNameField = { name: "firstName", label: "Име", type: "text" };
const lastNameField = { name: "lastName", label: "Фамилия", type: "text" };

/** Описва страниците със списъци. "source" казва откъде идват възможностите за избор. */
export const entityDefinitions = [
    {
        title: "Ученици",
        path: "students",
        fields: [
            firstNameField,
            lastNameField,
            { name: "classId", label: "Клас", type: "select", source: "classes" },
        ],
    },
    {
        title: "Учители",
        path: "teachers",
        fields: [
            firstNameField,
            lastNameField,
            { name: "subjectIds", label: "Предмети", type: "checkboxes", source: "subjects" },
        ],
    },
    { title: "Класове", path: "classes", fields: [nameField] },
    { title: "Предмети", path: "subjects", fields: [nameField] },
    { title: "Кабинети", path: "rooms", fields: [nameField] },
];
