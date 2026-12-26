export function personName(person) {
    return `${person.firstName} ${person.lastName}`;
}

/** Прави списък за избор от обекти, които идват от сървъра. */
export function toOptions(items) {
    return items.map((item) => ({ value: item.id, label: item.name ?? personName(item) }));
}

export function findLabel(options, value) {
    return options.find((option) => option.value === value)?.label ?? "";
}
