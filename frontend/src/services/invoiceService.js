
const API_BASE_URL = 'http://localhost:8080/api/invoices';

// Get all invoices
export const getAllInvoices = async () => {
  const response = await fetch(API_BASE_URL);

  if (!response.ok) {
    throw new Error('Failed to fetch invoices');
  }

  return await response.json();
};

// Get invoice by ID
export const getInvoiceById = async (id) => {
  const response = await fetch(`${API_BASE_URL}/${id}`);

  if (!response.ok) {
    throw new Error('Failed to fetch invoice details');
  }

  return await response.json();
};

// Get invoices requiring human review
export const getInvoicesForReview = async () => {
  const response = await fetch(`${API_BASE_URL}/review`);

  if (!response.ok) {
    throw new Error('Failed to fetch invoices for review');
  }

  return await response.json();
};

// Upload invoice
export const uploadInvoice = async (file) => {
  const formData = new FormData();

  formData.append('file', file);

  const response = await fetch(`${API_BASE_URL}/upload`, {
    method: 'POST',
    body: formData
  });

  if (!response.ok) {
    throw new Error('Invoice upload failed');
  }

  return await response.json();
};
