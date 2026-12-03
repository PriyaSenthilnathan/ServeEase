
import React, { useEffect, useState } from 'react';
import API from '../services/api';

function AdminPanel() {
    const [dashboard, setDashboard] = useState({});
    const [users, setUsers] = useState([]);
    const [providers, setProviders] = useState([]);
    const [categories, setCategories] = useState([]);

    const [loading, setLoading] = useState(true);
    const [usersLoading, setUsersLoading] = useState(true);
    const [providersLoading, setProvidersLoading] = useState(true);
    const [categoriesLoading, setCategoriesLoading] = useState(true);

    const [error, setError] = useState('');
    const [usersError, setUsersError] = useState('');
    const [providersError, setProvidersError] = useState('');
    const [categoriesError, setCategoriesError] = useState('');

    const [message, setMessage] = useState('');
    const [categoryName, setCategoryName] = useState('');
    const [categoryDescription, setCategoryDescription] = useState('');
    const [editingCategoryId, setEditingCategoryId] = useState(null);
    const [categorySaving, setCategorySaving] = useState(false);

    const [bookings, setBookings] = useState([]);
    const [bookingsLoading, setBookingsLoading] = useState(true);
    const [bookingsError, setBookingsError] = useState('');

    const [documents, setDocuments] = useState([]);
    const [documentsLoading, setDocumentsLoading] = useState(true);
    const [documentsError, setDocumentsError] = useState('');
    const [selectedFile, setSelectedFile] = useState(null);
    const [documentUploading, setDocumentUploading] = useState(false);

    const fetchDashboard = async () => {
        try {
            const response = await API.get('/admin/dashboard');
            setDashboard(response.data);
        } catch (err) {
            console.error('Dashboard error:', err);
            setError('Unable to load admin dashboard.');
        } finally {
            setLoading(false);
        }
    };

    const fetchUsers = async () => {
        try {
            setUsersLoading(true);
            setUsersError('');
            const response = await API.get('/admin/users');
            setUsers(response.data);
        } catch (err) {
            console.error('Users error:', err);
            setUsersError('Unable to load users.');
        } finally {
            setUsersLoading(false);
        }
    };

    const fetchProviders = async () => {
        try {
            setProvidersLoading(true);
            setProvidersError('');
            const response = await API.get('/admin/providers');
            setProviders(response.data);
        } catch (err) {
            console.error('Providers error:', err);
            setProvidersError('Unable to load providers.');
        } finally {
            setProvidersLoading(false);
        }
    };

    const fetchCategories = async () => {
        try {
            setCategoriesLoading(true);
            setCategoriesError('');
            const response = await API.get('/admin/categories');
            setCategories(response.data);
        } catch (err) {
            console.error('Categories error:', err);
            setCategoriesError('Unable to load categories.');
        } finally {
            setCategoriesLoading(false);
        }
    };

    const fetchBookings = async () => {
        try {
            setBookingsLoading(true);
            setBookingsError('');
            const response = await API.get('/admin/bookings');
            setBookings(response.data);
        } catch (err) {
            console.error('Bookings error:', err);
            setBookingsError('Unable to load bookings.');
        } finally {
            setBookingsLoading(false);
        }
    };

    const fetchDocuments = async () => {
        try {
            setDocumentsLoading(true);
            setDocumentsError('');
            const response = await API.get('/admin/documents');
            setDocuments(response.data);
        } catch (err) {
            console.error('Documents error:', err);
            setDocumentsError('Unable to load documents.');
        } finally {
            setDocumentsLoading(false);
        }
    };

    useEffect(() => {
        fetchDashboard();
        fetchUsers();
        fetchProviders();
        fetchCategories();
        fetchBookings();
        fetchDocuments();
    }, []);

    const handleProviderStatus = async (provider) => {
        const newStatus = !provider.active;

        try {
            setMessage('');
            await API.put(`/admin/providers/${provider.id}/status`, {
                active: newStatus
            });

            setMessage(
                `${provider.businessName} ${newStatus ? 'activated' : 'deactivated'} successfully.`
            );

            await fetchProviders();
        } catch (err) {
            console.error('Provider status error:', err);
            setProvidersError('Unable to update provider status.');
        }
    };

    const resetCategoryForm = () => {
        setCategoryName('');
        setCategoryDescription('');
        setEditingCategoryId(null);
    };

    const handleEditCategory = (category) => {
        setEditingCategoryId(category.id);
        setCategoryName(category.name);
        setCategoryDescription(category.description);
        setMessage('');
    };

    const handleCategorySubmit = async (e) => {
        e.preventDefault();

        if (!categoryName.trim() || !categoryDescription.trim()) {
            setCategoriesError('Please enter both category name and description.');
            return;
        }

        try {
            setCategorySaving(true);
            setCategoriesError('');
            setMessage('');

            const categoryData = {
                name: categoryName.trim(),
                description: categoryDescription.trim()
            };

            if (editingCategoryId) {
                await API.put(
                    `/admin/categories/${editingCategoryId}`,
                    categoryData
                );
                setMessage('Category updated successfully.');
            } else {
                await API.post('/admin/categories', categoryData);
                setMessage('Category added successfully.');
            }

            resetCategoryForm();
            await fetchCategories();
        } catch (err) {
            console.error('Category save error:', err);
            setCategoriesError(
                err.response?.data?.message || 'Unable to save category.'
            );
        } finally {
            setCategorySaving(false);
        }
    };

    const handleDeleteCategory = async (category) => {
        const confirmed = window.confirm(
            `Are you sure you want to delete "${category.name}"?`
        );

        if (!confirmed) return;

        try {
            setCategoriesError('');
            setMessage('');

            await API.delete(`/admin/categories/${category.id}`);
            setMessage('Category deleted successfully.');

            if (editingCategoryId === category.id) {
                resetCategoryForm();
            }

            await fetchCategories();
        } catch (err) {
            console.error('Category delete error:', err);
            setCategoriesError(
                err.response?.data?.message || 'Unable to delete category.'
            );
        }
    };

    const handleCancelBooking = async (booking) => {
        const confirmed = window.confirm(
            `Are you sure you want to cancel the booking for ${booking.customerName}?`
        );

        if (!confirmed) return;

        try {
            setBookingsError('');
            setMessage('');

            await API.put(`/admin/bookings/${booking.id}/cancel`);
            setMessage('Booking cancelled successfully.');

            await fetchBookings();
        } catch (err) {
            console.error('Booking cancellation error:', err);
            setBookingsError(
                err.response?.data?.message || 'Unable to cancel booking.'
            );
        }
    };

    const handleUploadDocument = async (e) => {
        e.preventDefault();

        if (!selectedFile) {
            setDocumentsError('Please select a document.');
            return;
        }

        const formData = new FormData();
        formData.append('file', selectedFile);

        try {
            setDocumentUploading(true);
            setDocumentsError('');
            setMessage('');

            await API.post('/rag/documents', formData);

            setMessage('Document uploaded and processed successfully.');
            setSelectedFile(null);
            e.target.reset();

            await fetchDocuments();
        } catch (err) {
            console.error('Document upload error:', err);
            setDocumentsError(
                err.response?.data?.message ||
                err.response?.data?.detail ||
                'Unable to upload document.'
            );
        } finally {
            setDocumentUploading(false);
        }
    };

    const handleDeleteDocument = async (document) => {
        const confirmed = window.confirm(
            `Are you sure you want to delete "${document.fileName}"?`
        );

        if (!confirmed) return;

        try {
            setDocumentsError('');
            setMessage('');

            await API.delete(`/admin/documents/${document.id}`);
            setMessage('Document deleted successfully.');

            await fetchDocuments();
        } catch (err) {
            console.error('Document deletion error:', err);
            setDocumentsError(
                err.response?.data?.message || 'Unable to delete document.'
            );
        }
    };

    const formatLabel = (label) =>
        label.replace(/([A-Z])/g, ' $1')
            .replace(/^./, char => char.toUpperCase());

    if (loading) return <p>Loading admin dashboard...</p>;
    if (error) return <p className="error-message">{error}</p>;

    const userColumns = users.length > 0
        ? Object.keys(users[0]).filter(key => key.toLowerCase() !== 'id')
        : [];

    return (
        <section className="admin-section">

            {/* Dashboard */}
            <div className="section-heading">
                <h2>Admin Dashboard</h2>
                <p>Manage and monitor ServeEase.</p>
            </div>

            <div className="admin-dashboard-grid">
                {Object.entries(dashboard)
                    .filter(([, value]) => typeof value === 'number')
                    .map(([key, value]) => (
                        <div className="admin-stat-card" key={key}>
                            <h3>{formatLabel(key)}</h3>
                            <p>{value}</p>
                        </div>
                    ))}
            </div>

            {/* User Management */}
            <div className="admin-management-section">
                <div className="admin-section-header">
                    <div>
                        <h2>User Management</h2>
                        <p>View all registered ServeEase users.</p>
                    </div>

                    <button
                        className="admin-action-btn"
                        onClick={fetchUsers}
                        disabled={usersLoading}
                    >
                        {usersLoading ? 'Loading...' : 'Refresh Users'}
                    </button>
                </div>

                {usersLoading ? (
                    <p>Loading users...</p>
                ) : usersError ? (
                    <p className="error-message">{usersError}</p>
                ) : users.length === 0 ? (
                    <p>No users found.</p>
                ) : (
                    <>
                        <p className="admin-result-count">
                            Total users: {users.length}
                        </p>

                        <div className="admin-table-wrapper">
                            <table className="admin-table">
                                <thead>
                                    <tr>
                                        <th>S.No</th>
                                        {userColumns.map(column => (
                                            <th key={column}>{formatLabel(column)}</th>
                                        ))}
                                    </tr>
                                </thead>

                                <tbody>
                                    {users.map((user, index) => (
                                        <tr key={user.id || index}>
                                            <td>{index + 1}</td>
                                            {userColumns.map(column => (
                                                <td key={column}>{user[column] ?? '-'}</td>
                                            ))}
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    </>
                )}
            </div>

            {/* Provider Management */}
            <div className="admin-management-section">
                <div className="admin-section-header">
                    <div>
                        <h2>Provider Management</h2>
                        <p>View and manage registered service providers.</p>
                    </div>

                    <button
                        className="admin-action-btn"
                        onClick={fetchProviders}
                        disabled={providersLoading}
                    >
                        {providersLoading ? 'Loading...' : 'Refresh Providers'}
                    </button>
                </div>

                {message && <p className="success-message">{message}</p>}

                {providersLoading ? (
                    <p>Loading providers...</p>
                ) : providersError ? (
                    <p className="error-message">{providersError}</p>
                ) : providers.length === 0 ? (
                    <p>No providers found.</p>
                ) : (
                    <>
                        <p className="admin-result-count">
                            Total providers: {providers.length}
                        </p>

                        <div className="admin-table-wrapper">
                            <table className="admin-table">
                                <thead>
                                    <tr>
                                        <th>S.No</th>
                                        <th>Name</th>
                                        <th>Email</th>
                                        <th>Phone</th>
                                        <th>Business Name</th>
                                        <th>Description</th>
                                        <th>Experience</th>
                                        <th>Status</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {providers.map((provider, index) => (
                                        <tr key={provider.id}>
                                            <td>{index + 1}</td>
                                            <td>{provider.name}</td>
                                            <td>{provider.email}</td>
                                            <td>{provider.phone}</td>
                                            <td>{provider.businessName}</td>
                                            <td>{provider.description || '-'}</td>
                                            <td>{provider.experienceYears} years</td>
                                            <td>
                                                <span className={
                                                    provider.active
                                                        ? 'provider-status active'
                                                        : 'provider-status inactive'
                                                }>
                                                    {provider.active ? 'Active' : 'Inactive'}
                                                </span>
                                            </td>
                                            <td>
                                                <button
                                                    className={`provider-toggle-btn ${provider.active ? 'deactivate' : 'activate'}`}
                                                    onClick={() => handleProviderStatus(provider)}
                                                >
                                                    {provider.active ? 'Deactivate' : 'Activate'}
                                                </button>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    </>
                )}
            </div>

            {/* Booking Management */}
            <div className="admin-management-section">
                <div className="admin-section-header">
                    <div>
                        <h2>Booking Management</h2>
                        <p>View and manage customer service bookings.</p>
                    </div>

                    <button
                        className="admin-action-btn"
                        onClick={fetchBookings}
                        disabled={bookingsLoading}
                    >
                        {bookingsLoading ? 'Loading...' : 'Refresh Bookings'}
                    </button>
                </div>

                {bookingsError && (
                    <p className="error-message">{bookingsError}</p>
                )}

                {bookingsLoading ? (
                    <p>Loading bookings...</p>
                ) : bookings.length === 0 ? (
                    <p>No bookings found.</p>
                ) : (
                    <>
                        <p className="admin-result-count">
                            Total bookings: {bookings.length}
                        </p>

                        <div className="admin-table-wrapper">
                            <table className="admin-table">
                                <thead>
                                    <tr>
                                        <th>S.No</th>
                                        <th>Customer</th>
                                        <th>Provider</th>
                                        <th>Service</th>
                                        <th>Date</th>
                                        <th>Start Time</th>
                                        <th>End Time</th>
                                        <th>Status</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {bookings.map((booking, index) => (
                                        <tr key={booking.id}>
                                            <td>{index + 1}</td>
                                            <td>{booking.customerName || '-'}</td>
                                            <td>{booking.providerName || '-'}</td>
                                            <td>{booking.serviceName || '-'}</td>
                                            <td>{booking.bookingDate || '-'}</td>
                                            <td>{booking.startTime ? String(booking.startTime).slice(0, 5) : '-'}</td>
                                            <td>{booking.endTime ? String(booking.endTime).slice(0, 5) : '-'}</td>
                                            <td>
                                                <span className={`booking-status ${String(booking.status).toLowerCase()}`}>
                                                    {booking.status}
                                                </span>
                                            </td>
                                            <td>
                                                {booking.status !== 'CANCELLED' ? (
                                                    <button
                                                        className="category-delete-btn"
                                                        onClick={() => handleCancelBooking(booking)}
                                                    >
                                                        Cancel
                                                    </button>
                                                ) : (
                                                    <span className="booking-cancelled-label">Cancelled</span>
                                                )}
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    </>
                )}
            </div>

            {/* Category Management */}
            <div className="admin-management-section">
                <div className="admin-section-header">
                    <div>
                        <h2>Category Management</h2>
                        <p>Add, edit and manage service categories.</p>
                    </div>

                    <button
                        className="admin-action-btn"
                        onClick={fetchCategories}
                        disabled={categoriesLoading}
                    >
                        {categoriesLoading ? 'Loading...' : 'Refresh Categories'}
                    </button>
                </div>

                {message && <p className="success-message">{message}</p>}

                <form className="category-form" onSubmit={handleCategorySubmit}>
                    <h3>{editingCategoryId ? 'Edit Category' : 'Add New Category'}</h3>

                    <div className="category-form-fields">
                        <div className="category-input-group">
                            <label>Category Name</label>
                            <input
                                type="text"
                                value={categoryName}
                                onChange={(e) => setCategoryName(e.target.value)}
                                placeholder="Enter category name"
                                maxLength={100}
                                required
                            />
                        </div>

                        <div className="category-input-group">
                            <label>Description</label>
                            <textarea
                                value={categoryDescription}
                                onChange={(e) => setCategoryDescription(e.target.value)}
                                placeholder="Enter category description"
                                maxLength={500}
                                rows={3}
                                required
                            />
                        </div>
                    </div>

                    <div className="category-form-actions">
                        <button type="submit" className="admin-action-btn" disabled={categorySaving}>
                            {categorySaving ? 'Saving...' : editingCategoryId ? 'Update Category' : 'Add Category'}
                        </button>

                        {editingCategoryId && (
                            <button type="button" className="category-cancel-btn" onClick={resetCategoryForm}>
                                Cancel
                            </button>
                        )}
                    </div>
                </form>

                {categoriesError && <p className="error-message">{categoriesError}</p>}

                {categoriesLoading ? (
                    <p>Loading categories...</p>
                ) : categories.length === 0 ? (
                    <p>No categories found.</p>
                ) : (
                    <>
                        <p className="admin-result-count">Total categories: {categories.length}</p>

                        <div className="admin-table-wrapper">
                            <table className="admin-table">
                                <thead>
                                    <tr>
                                        <th>S.No</th>
                                        <th>Category Name</th>
                                        <th>Description</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {categories.map((category, index) => (
                                        <tr key={category.id}>
                                            <td>{index + 1}</td>
                                            <td>{category.name}</td>
                                            <td>{category.description}</td>
                                            <td>
                                                <div className="category-actions">
                                                    <button className="category-edit-btn" onClick={() => handleEditCategory(category)}>
                                                        Edit
                                                    </button>
                                                    <button className="category-delete-btn" onClick={() => handleDeleteCategory(category)}>
                                                        Delete
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    </>
                )}
            </div>

            {/* Document Management */}
            <div className="admin-management-section">
                <div className="admin-section-header">
                    <div>
                        <h2>Document Management</h2>
                        <p>Upload and manage knowledge documents for the AI assistant.</p>
                    </div>

                    <button
                        className="admin-action-btn"
                        onClick={fetchDocuments}
                        disabled={documentsLoading}
                    >
                        {documentsLoading ? 'Loading...' : 'Refresh Documents'}
                    </button>
                </div>

                <form className="category-form" onSubmit={handleUploadDocument}>
                    <h3>Upload Knowledge Document</h3>

                    <div className="category-form-fields">
                        <div className="category-input-group">
                            <label>Select Document (PDF, DOCX, TXT)</label>
                            <input
                                type="file"
                                accept=".pdf,.docx,.txt"
                                onChange={(e) => setSelectedFile(e.target.files[0] || null)}
                                required
                            />
                        </div>
                    </div>

                    <div className="category-form-actions">
                        <button
                            type="submit"
                            className="admin-action-btn"
                            disabled={documentUploading}
                        >
                            {documentUploading ? 'Uploading...' : 'Upload Document'}
                        </button>
                    </div>
                </form>

                {message && <p className="success-message">{message}</p>}

                {documentsError && <p className="error-message">{documentsError}</p>}

                {documentsLoading ? (
                    <p>Loading documents...</p>
                ) : documents.length === 0 ? (
                    <p>No documents uploaded yet.</p>
                ) : (
                    <>
                        <p className="admin-result-count">
                            Total documents: {documents.length}
                        </p>

                        <div className="admin-table-wrapper">
                            <table className="admin-table">
                                <thead>
                                    <tr>
                                        <th>S.No</th>
                                        <th>File Name</th>
                                        <th>Content Type</th>
                                        <th>Chunks</th>
                                        <th>Uploaded At</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {documents.map((document, index) => (
                                        <tr key={document.id}>
                                            <td>{index + 1}</td>
                                            <td>{document.fileName}</td>
                                            <td>{document.contentType || '-'}</td>
                                            <td>{document.chunkCount}</td>
                                            <td>
                                                {document.uploadedAt
                                                    ? new Date(document.uploadedAt).toLocaleString()
                                                    : '-'}
                                            </td>
                                            <td>
                                                <button
                                                    className="category-delete-btn"
                                                    onClick={() => handleDeleteDocument(document)}
                                                >
                                                    Delete
                                                </button>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    </>
                )}
            </div>

        </section>
    );
}

export default AdminPanel;
