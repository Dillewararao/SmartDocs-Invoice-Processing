
import { useEffect, useState } from 'react';
import { getInvoiceById } from '../services/invoiceService';

function InvoiceDetails({ invoiceId }) {
  const [invoice, setInvoice] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchInvoice = async () => {
      try {
        setLoading(true);
        setError('');

        const data = await getInvoiceById(invoiceId);
        setInvoice(data);

      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    if (invoiceId) {
      fetchInvoice();
    }
  }, [invoiceId]);

  const formatDate = (date) => {
    if (!date) return '--';

    return new Date(date).toLocaleDateString('en-IN');
  };

  const formatAmount = (amount, currency) => {
    if (amount == null) return '--';

    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: currency || 'INR'
    }).format(amount);
  };

  if (loading) {
    return <p>Loading invoice details...</p>;
  }

  if (error) {
    return <p className="error-message">{error}</p>;
  }

  if (!invoice) {
    return <p>Invoice not found.</p>;
  }

  return (
    <div className="invoice-details-page">

      <div className="invoice-details-heading">
        <h1>Invoice Details</h1>
        <p>View complete information about this invoice.</p>
      </div>

      <div className="details-card">

        <h2>Basic Information</h2>

        <div className="details-grid">
          <div>
            <label>Invoice Number</label>
            <p>{invoice.invoiceNumber || '--'}</p>
          </div>

          <div>
            <label>Vendor Name</label>
            <p>{invoice.vendor?.vendorName || '--'}</p>
          </div>

          <div>
            <label>Invoice Date</label>
            <p>{formatDate(invoice.invoiceDate)}</p>
          </div>

          <div>
            <label>Due Date</label>
            <p>{formatDate(invoice.dueDate)}</p>
          </div>

          <div>
            <label>Vendor ID</label>
            <p>{invoice.vendor?.id ?? '--'}</p>
          </div>

          <div>
            <label>Invoice ID</label>
            <p>{invoice.id}</p>
          </div>
        </div>

      </div>

      <div className="details-card">

        <h2>Amount Information</h2>

        <div className="details-grid">
          <div>
            <label>Subtotal</label>
            <p>{formatAmount(invoice.subtotal, invoice.currency)}</p>
          </div>

          <div>
            <label>Tax</label>
            <p>{formatAmount(invoice.tax, invoice.currency)}</p>
          </div>

          <div>
            <label>Total Amount</label>
            <p>{formatAmount(invoice.total, invoice.currency)}</p>
          </div>

          <div>
            <label>Currency</label>
            <p>{invoice.currency || '--'}</p>
          </div>
        </div>

      </div>

      <div className="details-card">

        <h2>Review Information</h2>

        <div className="details-grid">
          <div>
            <label>Review Status</label>
            <p>{invoice.reviewStatus || '--'}</p>
          </div>

          <div>
            <label>Review Reason</label>
            <p>{invoice.reviewReason || '--'}</p>
          </div>

          <div>
            <label>Created At</label>
            <p>{formatDate(invoice.createdAt)}</p>
          </div>
        </div>

      </div>

    </div>
  );
}

export default InvoiceDetails;
