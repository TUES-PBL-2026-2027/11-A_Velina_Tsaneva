import { create, getAll, remove, update } from "../api.js";
import { createEntityTable, toText } from "../components/entityTable.js";
import { openFormDialog } from "../components/formDialog.js";
import { createElement } from "../dom.js";
import { toOptions } from "../labels.js";

/** Страница със списък, търсене и бутони за добавяне, промяна и изтриване. */
export async function showEntities(page, { title, path, fields: definitions }) {
    const fields = await Promise.all(definitions.map(loadOptions));
    let items = await getAll(path);

    const error = createElement("p", { className: "error", role: "alert" });
    const search = createElement("input", { type: "search", placeholder: "Търсене..." });
    search.setAttribute("aria-label", "Търсене");
    const addButton = createElement("button", { className: "primary", textContent: "+ Добави" });
    const list = createElement("div");
    page.replaceChildren(
        createElement("h2", { textContent: title }),
        createElement("div", { className: "toolbar" }, [search, addButton]),
        error,
        list,
    );

    function showItems() {
        const found = items.filter((item) => matchesSearch(fields, item, search.value));
        list.replaceChildren(createEntityTable({ fields, items: found, onEdit: openEdit, onDelete: deleteItem }));
    }

    async function reload() {
        error.textContent = "";
        items = await getAll(path);
        showItems();
    }

    function openAdd() {
        openFormDialog({
            title: `${title}: нов запис`,
            fields,
            values: {},
            onSave: async (values) => {
                await create(path, values);
                await reload();
            },
        });
    }

    function openEdit(item) {
        openFormDialog({
            title: `${title}: промяна`,
            fields,
            values: item,
            onSave: async (values) => {
                await update(path, item.id, values);
                await reload();
            },
        });
    }

    async function deleteItem(item) {
        if (!confirm("Сигурни ли сте, че искате да изтриете записа?")) {
            return;
        }
        try {
            await remove(path, item.id);
            await reload();
        } catch (problem) {
            error.textContent = problem.message;
        }
    }

    search.addEventListener("input", showItems);
    addButton.addEventListener("click", openAdd);
    showItems();
}

async function loadOptions(field) {
    if (!field.source) {
        return field;
    }
    return { ...field, options: toOptions(await getAll(field.source)) };
}

function matchesSearch(fields, item, searchText) {
    const itemText = fields.map((field) => toText(field, item)).join(" ");
    return itemText.toLowerCase().includes(searchText.trim().toLowerCase());
}
