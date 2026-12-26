const DEFAULT_ERROR = "Сървърът не отговаря. Опитай пак след малко.";

export function getAll(path) {
    return sendRequest("GET", path);
}

export function create(path, data) {
    return sendRequest("POST", path, data);
}

export function update(path, id, data) {
    return sendRequest("PUT", `${path}/${id}`, data);
}

export function remove(path, id) {
    return sendRequest("DELETE", `${path}/${id}`);
}

async function sendRequest(method, path, data) {
    const response = await fetch(`/api/${path}`, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
    });
    const answer = await readJson(response);
    if (!response.ok) {
        throw new Error(answer?.message ?? DEFAULT_ERROR);
    }
    return answer;
}

/** При промяна и изтриване отговорът е празен, затова няма какво да се чете. */
async function readJson(response) {
    const isJson = response.headers.get("Content-Type")?.includes("json");
    return isJson ? response.json() : null;
}
