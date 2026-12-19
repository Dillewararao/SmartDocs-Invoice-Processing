\# The Invoice That Almost Got Paid – SmartDocs

\*\*Candidate:\*\* Dangeti Dilleswara Rao



\## 1. The Problem, in My Words



A city council's accounts team receives hundreds of supplier invoices every week in PDF and scanned-image formats. Manually entering invoice information into a payment system can lead to errors, duplicate payments, and delays.



The objective of this project is to build a web-based invoice processing application that extracts important invoice information, identifies potential duplicate invoices, validates invoice data, and highlights invoices that require human review.



I developed SmartDocs, a full-stack invoice processing application that helps reduce manual data entry and makes invoice review more reliable.



\## 2. Questions I Asked and Questions I'd Still Ask



Before developing the application, I considered the following questions that I would ask the council.



| Question | Assumption made |

|---|---|

| What invoice formats should the application support? | PDF and common image formats such as PNG and JPG. |

| Can invoices be scanned documents? | Yes. OCR should support scanned PDFs and images. |

| How should duplicate invoices be identified? | Matching vendor and normalized invoice number should trigger human review. |

| Should duplicate invoices be automatically rejected? | No. They should be retained and flagged for human review. |

| What information should be extracted? | Vendor name, invoice number, invoice date, due date, subtotal, tax, total, and currency. |

| What should happen when information is missing? | The invoice should be flagged for human review. |

| Should invoice data be stored? | Yes. Processed invoice information should be stored in a database. |

| Who makes the final payment decision? | A human clerk should review flagged invoices before approval. |



\### Questions I Would Still Ask the Council



\- Are invoice numbers unique globally or only within each vendor?

\- What is the expected extraction accuracy?

\- Which languages and currencies must be supported?

\- What invoice size and file-size limits are expected?

\- What security, access-control, and data-retention requirements apply?

\- Should the system integrate with an existing accounting or payment platform?

\- Should clerks be able to edit extracted information and maintain an audit history?



These questions would help determine the requirements before deploying the application in a real council environment.



\## 3. Assumptions I Made



Since the challenge did not specify every business rule, I made the following assumptions:



1\. The application accepts PDF, PNG, JPG, and JPEG invoice files.

2\. Both text-based PDFs and scanned documents should be supported.

3\. PDF text extraction is used for text-based PDFs.

4\. OCR is used when documents contain scanned images or image-based text.

5\. Vendor name and normalized invoice number are used together for duplicate detection.

6\. Potential duplicates are saved but flagged for human review instead of being automatically rejected.

7\. Invoices with missing or invalid required information should not be treated as automatically approved.

8\. MySQL is used to store invoice and vendor information.

9\. Human review is required for invoices that need additional verification.



These assumptions can be refined after discussions with the council.



\## 4. What I Built and How It Works



SmartDocs is a full-stack web application developed using Java Spring Boot and React.



\### Main Features



\- Invoice upload: Upload PDF and image-based invoices.

\- Text extraction: Extract text from selectable-text PDF documents.

\- OCR processing: Extract text from scanned PDFs and images using Tesseract OCR.

\- Invoice data extraction: Identify invoice details such as vendor, invoice number, dates, subtotal, tax, total, and currency.

\- Vendor management: Identify existing vendors or create new vendor records.

\- Invoice validation: Validate required invoice information and important field values.

\- Duplicate detection: Identify potential duplicates using vendor and normalized invoice number.

\- Human review: Flag invoices that need manual verification.

\- Dashboard: Display invoice statistics.

\- Invoice management: View invoice records and individual invoice details.



\### Technology Stack



\*\*Backend\*\*

\- Java 17

\- Spring Boot

\- Spring Data JPA

\- Hibernate

\- Maven

\- MySQL

\- Apache PDFBox

\- Tess4J

\- Tesseract OCR



\*\*Frontend\*\*

\- React

\- JavaScript

\- HTML

\- CSS

\- Vite



\*\*Tools\*\*

\- IntelliJ IDEA

\- Visual Studio Code

\- Postman

\- Git

\- GitHub



\### Application Architecture



The application follows a frontend-backend architecture.



1\. The React frontend allows users to upload invoices and view invoice information.

2\. Spring Boot exposes REST APIs to handle frontend requests.

3\. The invoice extraction service coordinates document text extraction and structured data extraction.

4\. PDFBox extracts text from text-based PDF documents.

5\. Tesseract OCR processes scanned documents and images.

6\. The validation service checks required invoice information.

7\. The duplicate detection service checks vendor and normalized invoice number.

8\. The invoice and vendor information is stored in MySQL.

9\. Invoices requiring additional verification are marked for human review.



\### Project Structure



```text

SmartDocs-Invoice-Processing/

│

├── frontend/

│   ├── src/

│   │   ├── pages/

│   │   │   ├── Dashboard.jsx

│   │   │   ├── UploadInvoice.jsx

│   │   │   ├── InvoiceList.jsx

│   │   │   ├── InvoiceDetails.jsx

│   │   │   └── HumanReview.jsx

│   │   ├── services/

│   │   │   └── invoiceService.js

│   │   ├── App.jsx

│   │   └── main.jsx

│   └── package.json

│

├── invoice-processing/

│   ├── src/

│   │   ├── main/

│   │   │   ├── java/

│   │   │   └── resources/

│   │   └── test/

│   ├── pom.xml

│   └── mvnw

│

├── screenshots/

│   ├── dashboard.png

│   ├── upload.png

│   ├── invoices.png

│   └── humanreview.png

│

├── .gitignore

└── README.md

```



\### How to Run the Application



\#### Prerequisites



\- Java 17

\- Maven

\- Node.js and npm

\- MySQL

\- Tesseract OCR



\#### Step 1: Clone the Repository



```bash

git clone https://github.com/Dillewararao/SmartDocs-Invoice-Processing.git

cd SmartDocs-Invoice-Processing

```



\#### Step 2: Configure the Database



1\. Start MySQL.

2\. Create a database for the application.

3\. Create `application.properties` inside:



`invoice-processing/src/main/resources/`



4\. Configure your local database credentials.



Example:



```properties

spring.datasource.url=jdbc:mysql://localhost:3306/YOUR\_DATABASE\_NAME

spring.datasource.username=root

spring.datasource.password=Dilli@123



spring.jpa.hibernate.ddl-auto=update

spring.jpa.show-sql=true



server.port=8080

```



Configure the Tesseract OCR executable and tessdata paths according to your local installation and the application's configuration.



\*\*Note:\*\* Do not upload actual database credentials or local configuration files to GitHub.



\#### Step 3: Run the Backend



Open a terminal at the repository root:



```bash

cd invoice-processing

mvn spring-boot:run

```



Backend URL:



`http://localhost:8080`



\#### Step 4: Run the Frontend



Open another terminal at the repository root:



```bash

cd frontend

npm install

npm run dev

```



Frontend URL:



`http://localhost:5173`



\### API Endpoints



| Method | Endpoint | Description |

|---|---|---|

| GET | `/api/invoices` | Retrieve all invoices |

| GET | `/api/invoices/{id}` | Retrieve invoice by ID |

| GET | `/api/invoices/vendor/{vendorId}` | Retrieve invoices by vendor |

| GET | `/api/invoices/review` | Retrieve invoices requiring review |

| POST | `/api/invoices/upload` | Upload and process an invoice |



For the upload endpoint, the multipart form-data parameter is `file`.



\## 5. How I Checked It Works



I tested the application using invoice uploads and REST API requests through Postman and the React frontend.



\### Verification Log



The following scenarios form the verification checklist. Complete the actual result and evidence columns using your real test runs before submitting.



| Test | Invoice scenario | Expected result | Actual result / Evidence |

|---|---|---|---|

| 1 | Normal text-based PDF invoice | Extract invoice fields and save the invoice | \[Record actual result] |

| 2 | Scanned PDF invoice | Use OCR to extract available invoice information | \[Record actual result] |

| 3 | JPG or PNG invoice | Process the image and extract available information | \[Record actual result] |

| 4 | Duplicate invoice with the same vendor and invoice number | Flag the invoice for human review | \[Record actual result] |

| 5 | Invoice with missing or invalid information | Flag the invoice for human review | \[Record actual result] |

| 6 | Invoice with a different vendor but the same invoice number | Treat it according to the vendor-plus-invoice-number matching rule | \[Record actual result] |



\### How I Verified the Results



\- Uploaded invoice documents through the React interface.

\- Checked extracted information in the application.

\- Verified stored invoice records through the backend APIs.

\- Checked duplicate detection behavior using matching vendor and invoice numbers.

\- Checked the human review list.

\- Tested the API endpoints using Postman.



\*\*Testing evidence:\*\* Add the actual invoice files or screenshots and explain any extraction errors, corrections, or unexpected results. Do not report a test as passed unless you have verified it.



\## 6. How I Used AI Tools



I used ChatGPT as a development assistant during this challenge.



AI assistance included:



\- Understanding the problem statement and identifying requirements.

\- Discussing assumptions and possible duplicate detection rules.

\- Planning the backend architecture and frontend structure.

\- Understanding Spring Boot services, repositories, controllers, and REST API integration.

\- Troubleshooting development errors.

\- Reviewing implementation approaches.

\- Preparing project documentation.



I implemented and tested the application, reviewed the generated code, and made development decisions based on the challenge requirements.



AI was used as an assistance tool. I remain responsible for understanding and explaining the submitted implementation.



\*\*ChatGPT conversation transcript:\*\* \[Add your ChatGPT share link or attach the transcript file.]



\## 7. Known Limitations



\- Invoice extraction uses rule-based parsing and OCR rather than a trained AI document-understanding model.

\- Extraction accuracy can vary depending on invoice layout, image quality, and text formatting.

\- Unusual invoice formats may require additional extraction rules.

\- Line-item extraction and structured line-item storage are not fully implemented.

\- Duplicate detection currently relies on vendor name and normalized invoice number.

\- Human review is represented through review flags; a complete clerk approval workflow and audit history would require further development.

\- The application has not been deployed for production use.

\- Authentication, role-based access control, and production-grade security need further implementation.



\## 8. What I'd Do Next With More Time



\- Integrate an AI-based document extraction model for more flexible invoice layouts.

\- Improve OCR accuracy and support additional languages.

\- Extract and store individual invoice line items.

\- Add a clerk review and approval workflow.

\- Implement authentication and role-based access control.

\- Maintain an audit trail of invoice modifications and review decisions.

\- Improve duplicate detection with additional business rules.

\- Add automated tests and broader validation coverage.

\- Deploy the application using suitable hosting infrastructure.



\## 9. Application Screenshots



\### Dashboard



!\[SmartDocs Dashboard](screenshots/dashboard.png)



\### Upload Invoice



!\[Upload Invoice](screenshots/upload.png)



\### All Invoices



!\[All Invoices](screenshots/invoices.png)



\### Human Review



!\[Human Review](screenshots/humanreview.png)



\## 10. Demo



\*\*Demo video:\*\* https://drive.google.com/file/d/1VT3T3ZlUWDtGHrlToEM4y6inKXpLXAro/view?usp=drivesdk



\*\*GitHub Repository:\*\*  

https://github.com/Dillewararao/SmartDocs-Invoice-Processing



\## Author



\*\*Dangeti Dilleswara Rao\*\*



GitHub: https://github.com/Dillewararao



\---



\*SmartDocs – Making invoice processing smarter and more reliable.\*

