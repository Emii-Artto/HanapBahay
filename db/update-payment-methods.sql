-- HanapBahay: adds payment options to a database made with an OLDER schema.sql,
-- WITHOUT deleting your accounts, properties, clients, viewings or deals.
-- Run it ONCE in phpMyAdmin: click "hanapbahay" on the left > Import > choose this file > Import.
-- (A new laptop does not need it: importing the new schema.sql already has everything.)

USE hanapbahay;

-- "Cash" is now called "Spot Cash"
UPDATE payment_methods SET method_name = 'Spot Cash', description = 'Full payment at once'
WHERE method_name = 'Cash';

-- the payment options each property accepts (many-to-many)
CREATE TABLE IF NOT EXISTS property_payment_methods (
    property_id        INT NOT NULL,
    payment_method_id  INT NOT NULL,
    PRIMARY KEY (property_id, payment_method_id),
    FOREIGN KEY (property_id) REFERENCES properties(property_id) ON DELETE CASCADE,
    FOREIGN KEY (payment_method_id) REFERENCES payment_methods(payment_method_id)
);

-- properties that are already saved accept every method until the agent edits them
INSERT IGNORE INTO property_payment_methods (property_id, payment_method_id)
SELECT p.property_id, m.payment_method_id FROM properties p CROSS JOIN payment_methods m;

-- how each buyer plans to pay (NULL = any)
ALTER TABLE clients ADD COLUMN preferred_payment_id INT NULL AFTER preferred_type;
ALTER TABLE clients ADD FOREIGN KEY (preferred_payment_id) REFERENCES payment_methods(payment_method_id);
