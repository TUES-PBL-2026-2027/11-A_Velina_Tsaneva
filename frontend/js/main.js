import { createElement } from "./dom.js";
import { entityDefinitions } from "./entityDefinitions.js";
import { showEntities } from "./views/entityView.js";
import { showSchedule } from "./views/scheduleView.js";

const pages = [
    { title: "Разписание", show: showSchedule },
    ...entityDefinitions.map((definition) => ({
        title: definition.title,
        show: (page) => showEntities(page, definition),
    })),
];

const menu = document.querySelector("#menu");
const content = document.querySelector("#content");

async function openPage(selected, selectedButton) {
    for (const button of menu.children) {
        button.classList.toggle("active", button === selectedButton);
    }
    // Нова кутия за всяка страница: ако стара страница се зареди късно, няма да покрие новата.
    const page = createElement("section", {}, [createElement("p", { textContent: "Зареждане..." })]);
    content.replaceChildren(page);
    try {
        await selected.show(page);
    } catch (problem) {
        page.replaceChildren(createElement("p", { className: "error", textContent: problem.message }));
    }
}

for (const page of pages) {
    const button = createElement("button", { textContent: page.title });
    button.addEventListener("click", () => openPage(page, button));
    menu.append(button);
}

openPage(pages[0], menu.firstElementChild);
