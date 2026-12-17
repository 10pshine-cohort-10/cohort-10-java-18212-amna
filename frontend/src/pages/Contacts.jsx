
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import contactService from "../services/contactService";
import { useAuth } from "../context/useAuth";

function Contacts() {
    const navigate = useNavigate();
    const { logout } = useAuth();

    const [contacts, setContacts] = useState([]);
    const [keyword, setKeyword] = useState("");
    const [searchKeyword, setSearchKeyword] = useState("");
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    useEffect(() => {
        let isActive = true;

        const fetchContacts = async () => {
            try {
                const response = searchKeyword.trim()
                    ? await contactService.searchContacts(searchKeyword, page, 10)
                    : await contactService.getAllContacts(page, 10);

                if (!isActive) return;

                setContacts(response.data.content || []);
                setTotalPages(response.data.totalPages || 0);
                setError("");
            } catch (err) {
                if (!isActive) return;

                setError(
                    err.response?.data?.message ||
                    "Unable to load contacts. Please try again."
                );
            } finally {
                if (isActive) {
                    setLoading(false);
                }
            }
        };

        fetchContacts();

        return () => {
            isActive = false;
        };
    }, [page, searchKeyword]);

    const handleSearch = (event) => {
        event.preventDefault();
        setLoading(true);
        setError("");
        setPage(0);
        setSearchKeyword(keyword.trim());
    };

    const handleClearSearch = () => {
        setKeyword("");
        setLoading(true);
        setError("");
        setPage(0);
        setSearchKeyword("");
    };

    const handleDelete = async (id) => {
        const confirmed = window.confirm(
            "Are you sure you want to delete this contact?"
        );

        if (!confirmed) return;

        setLoading(true);
        setError("");

        try {
            await contactService.deleteContact(id);

            if (contacts.length === 1 && page > 0) {
                setPage((current) => current - 1);
            } else {
                const response = searchKeyword.trim()
                    ? await contactService.searchContacts(searchKeyword, page, 10)
                    : await contactService.getAllContacts(page, 10);

                setContacts(response.data.content || []);
                setTotalPages(response.data.totalPages || 0);
                setLoading(false);
            }
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to delete contact."
            );
            setLoading(false);
        }
    };

    const handlePrevious = () => {
        if (page > 0) {
            setLoading(true);
            setPage((current) => current - 1);
        }
    };

    const handleNext = () => {
        if (page + 1 < totalPages) {
            setLoading(true);
            setPage((current) => current + 1);
        }
    };

    return (
        <div className="contacts-container">
            <div className="contacts-header">
                <div>
                    <h1>My Contacts</h1>
                    <p>Manage your contacts in one place.</p>
                </div>

                <div className="header-actions">
                    <button onClick={() => navigate("/profile")}>
                        Profile
                    </button>

                    <button onClick={handleLogout}>
                        Logout
                    </button>

                    <button onClick={() => navigate("/contacts/new")}>
                        Add Contact
                    </button>
                </div>
            </div>

            <form onSubmit={handleSearch} className="search-form">
                <input
                    type="text"
                    placeholder="Search by name, email or phone"
                    value={keyword}
                    onChange={(event) => setKeyword(event.target.value)}
                />

                <button type="submit">Search</button>

                <button
                    type="button"
                    onClick={handleClearSearch}
                >
                    Clear
                </button>
            </form>

            {loading && <p>Loading contacts...</p>}

            {error && <p className="error-message">{error}</p>}

            {!loading && !error && contacts.length === 0 && (
                <p>No contacts found.</p>
            )}

            {!loading && !error && contacts.length > 0 && (
                <>
                    <div className="contacts-list">
                        {contacts.map((contact) => (
                            <div
                                className="contact-card"
                                key={contact.id}
                            >
                                <h3>
                                    {contact.firstName} {contact.lastName}
                                </h3>

                                <p>Email: {contact.email || "N/A"}</p>
                                <p>Phone: {contact.phone || "N/A"}</p>
                                <p>Company: {contact.company || "N/A"}</p>
                                <p>Address: {contact.address || "N/A"}</p>

                                <div className="contact-actions">
                                    <button
                                        onClick={() =>
                                            navigate(`/contacts/${contact.id}/edit`)
                                        }
                                    >
                                        Edit
                                    </button>

                                    <button
                                        onClick={() => handleDelete(contact.id)}
                                    >
                                        Delete
                                    </button>
                                </div>
                            </div>
                        ))}
                    </div>

                    <div className="pagination">
                        <button
                            disabled={page === 0 || loading}
                            onClick={handlePrevious}
                        >
                            Previous
                        </button>

                        <span>
                            Page {page + 1} of {Math.max(totalPages, 1)}
                        </span>

                        <button
                            disabled={page + 1 >= totalPages || loading}
                            onClick={handleNext}
                        >
                            Next
                        </button>
                    </div>
                </>
            )}
        </div>
    );
}

export default Contacts;
