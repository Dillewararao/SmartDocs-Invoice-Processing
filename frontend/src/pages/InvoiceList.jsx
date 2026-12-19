
import { useEffect, useState } from 'react';
import { getAllInvoices } from '../services/invoiceService';

function InvoiceList({ onViewInvoice }) {
  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchInvoices = async () => {
      try {
        const data = await getAllInvoices();
        setInvoices(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    fetchInvoices();
  }, []);

  const formatDate = (date) => {
    if (!date) {
      return '--';
    }

    return new Date(date).toLocaleDateString('en-IN');
  };

  const formatAmount = (amount, currency) => {
    if (amount == null) {
      return '--';
    }

    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: currency || 'INR'
    }).format(amount);
  };

  return (
    <div className="invoice-list-page">

      <div className="invoice-list-heading">
        <div>
          <h1>All Invoices</h1>
          <p>View and manage your uploaded invoices.</p>
        </div>
      </div>

      {loading && <p>Loading invoices...</p>}

      {error && <p className="error-message">{error}</p>}

      {!loading && !error && (
        <div className="invoice-table-container">
          <table>
            <thead>
              <tr>
                <th>Invoice Number</th>
                <th>Vendor</th>
                <th>Invoice Date</th>
                <th>Total Amount</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>
              {invoices.length === 0 ? (
                <tr>
                  <td colSpan="6" className="empty-message">
                    No invoices available yet.
                  </td>
                </tr>
              ) : (
                invoices.map((invoice) => (
                  <tr key={invoice.id}>
                    <td>{invoice.invoiceNumber || '--'}</td>

                    <td>
                      {invoice.vendor?.vendorName || '--'}
                    </td>

                    <td>{formatDate(invoice.invoiceDate)}</td>

                    <td>
                      {formatAmount(invoice.total, invoice.currency)}
                    </td>

                    <td>{invoice.reviewStatus || '--'}</td>

                    <td>
                      <button
                        type="button"
                        onClick={() => onViewInvoice(invoice.id)}
                      >
                        View
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

    </div>
  );
}

export default InvoiceList;
