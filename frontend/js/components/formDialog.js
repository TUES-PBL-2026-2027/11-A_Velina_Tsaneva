import { createElement } from "../dom.js";

/**
 * Отваря прозорец с форма. onSave получава попълнените данни, а бутонът за изтриване
 * се показва само ако има onDelete.
 * Ако сървърът откаже, прозорецът остава отворен и показва причината.
 */
export function openFormDialog({ title, fields, values, onSave, onDelete }) {
    const inputs = fields.map((field) => createInput(field, values[field.name]));
    const error = createElement("p", { className: "error", role: "alert" });
    const buttons = createElement("div", { className: "actions" });
    const form = createElement("form", {}, [
        createElement("h2", { textContent: title }),
        ...inputs.map((input) => input.element),
        error,
        buttons,
    ]);
    const dialog = createElement("dialog", {}, [form]);

    async function closeAfter(action) {
        // Докато чакаме сървъра, формата е заключена, за да не се запише два пъти.
        form.inert = true;
        try {
            await action();
            dialog.close();
        } catch (problem) {
            error.textContent = problem.message;
            form.inert = false;
        }
    }

    if (onDelete) {
        buttons.append(createButton("Изтрий", "danger", () => closeAfter(onDelete)));
    }
    buttons.append(
        createButton("Отказ", "", () => dialog.close()),
        createElement("button", { className: "primary", textContent: "Запази" }),
    );
    form.addEventListener("submit", (event) => {
        event.preventDefault();
        closeAfter(() => onSave(readValues(fields, inputs)));
    });
    dialog.addEventListener("close", () => dialog.remove());

    document.body.append(dialog);
    dialog.showModal();
}

function createButton(textContent, className, onclick) {
    return createElement("button", { type: "button", textContent, className, onclick });
}

function readValues(fields, inputs) {
    return Object.fromEntries(fields.map((field, index) => [field.name, inputs[index].read()]));
}

/** Всяко поле има element за показване и read() за прочитане на стойността. */
function createInput(field, value) {
    const creators = { text: createTextInput, select: createSelect, checkboxes: createCheckboxes };
    return creators[field.type](field, value);
}

function createTextInput(field, value = "") {
    const input = createElement("input", { type: "text", required: true, value });
    return { element: withLabel(field, input), read: () => input.value };
}

function createSelect(field, value) {
    const emptyOption = createElement("option", { value: "", textContent: "Избери..." });
    const options = field.options.map((option, index) =>
        createElement("option", { value: index, textContent: option.label, selected: option.value === value }));
    const select = createElement("select", { required: true }, [emptyOption, ...options]);
    return { element: withLabel(field, select), read: () => field.options[select.value].value };
}

function createCheckboxes(field, values = []) {
    const boxes = field.options.map((option) =>
        createElement("input", { type: "checkbox", checked: values.includes(option.value) }));
    const labels = field.options.map((option, index) =>
        createElement("label", { className: "checkbox" }, [boxes[index], option.label]));
    const element = createElement("fieldset", {}, [
        createElement("legend", { textContent: field.label }),
        ...labels,
    ]);
    const isChecked = (option, index) => boxes[index].checked;
    return { element, read: () => field.options.filter(isChecked).map((option) => option.value) };
}

function withLabel(field, input) {
    return createElement("label", {}, [field.label, input]);
}
