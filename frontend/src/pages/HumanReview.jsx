
import { useEffect, useState } from 'react';
import { getInvoicesForReview } from '../services/invoiceService';

function HumanReview() {
  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchReviewInvoices = async () => {
      try {
        const data = await getInvoicesForReview();
        setInvoices(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    fetchReviewInvoices();
  }, []);

  const duplicateCount = invoices.filter((invoice) =>
    invoice.reviewReason?.includes('Possible duplicate')
  ).length;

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
    <div className="human-review-page">

      <div className="review-heading">
        <h1>Human Review</h1>
        <p>
          Review invoices that require manual verification.
        </p>
      </div>

      {loading && <p>Loading review invoices...</p>}

      {error && <p className="error-message">{error}</p>}

      {!loading && !error && (
        <>
          <div className="review-summary">
            <div className="review-summary-card">
              <h3>Pending Reviews</h3>
              <h2>{invoices.length}</h2>
              <p>Invoices awaiting review</p>
            </div>

            <div className="review-summary-card">
              <h3>Possible Duplicates</h3>
              <h2>{duplicateCount}</h2>
              <p>Invoices flagged as duplicates</p>
            </div>
          </div>

          <div className="review-table-container">
            <h2>Invoices Requiring Review</h2>

            <table>
              <thead>
                <tr>
                  <th>Invoice Number</th>
                  <th>Vendor</th>
                  <th>Total Amount</th>
                  <th>Review Reason</th>
                  <th>Status</th>
                </tr>
              </thead>

              <tbody>
                {invoices.length === 0 ? (
                  <tr>
                    <td colSpan="5" className="empty-message">
                      No invoices require review currently.
                    </td>
                  </tr>
                ) : (
                  invoices.map((invoice) => (
                    <tr key={invoice.id}>
                      <td>{invoice.invoiceNumber || '--'}</td>

                      <td>
                        {invoice.vendor?.vendorName || '--'}
                      </td>

                      <td>
                        {formatAmount(invoice.total, invoice.currency)}
                      </td>

                      <td>{invoice.reviewReason || '--'}</td>

                      <td>{invoice.reviewStatus || '--'}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </>
      )}

    </div>
  );
}

export default HumanReview;
