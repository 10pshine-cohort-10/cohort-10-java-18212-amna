
import api from "./api";

const contactService = {
    getAllContacts: (page = 0, size = 10) =>
        api.get("/contacts", {
            params: { page, size },
        }),

    searchContacts: (keyword, page = 0, size = 10) =>
        api.get("/contacts/search", {
            params: { keyword, page, size },
        }),

    getContactById: (id) =>
        api.get(`/contacts/${id}`),

    createContact: (contact) =>
        api.post("/contacts", contact),

    updateContact: (id, contact) =>
        api.put(`/contacts/${id}`, contact),

    deleteContact: (id) =>
        api.delete(`/contacts/${id}`),
};

export default contactService;
