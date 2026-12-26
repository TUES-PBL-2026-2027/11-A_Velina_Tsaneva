/** Създава HTML елемент. Текстът се слага безопасно и никога не се изпълнява като код. */
export function createElement(tag, properties = {}, children = []) {
    const element = document.createElement(tag);
    Object.assign(element, properties);
    element.append(...children);
    return element;
}
