-- Sample Books Data
INSERT INTO books (title, author, isbn, genre, publisher, price, stock, rating, description, cover_image_url, published_date) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', '978-0743273565', 'FICTION', 'Scribner', 12.99, 50, 4.5, 'A story of the mysteriously wealthy Jay Gatsby and his love for Daisy Buchanan.', '/images/gatsby.jpg', '1925-04-10'),
('To Kill a Mockingbird', 'Harper Lee', '978-0061120084', 'FICTION', 'Harper Perennial', 14.99, 40, 4.8, 'The unforgettable novel of a childhood in a sleepy Southern town and the crisis of conscience that rocked it.', '/images/mockingbird.jpg', '1960-07-11'),
('1984', 'George Orwell', '978-0451524935', 'DYSTOPIAN', 'Signet Classic', 11.99, 60, 4.7, 'A dystopian social science fiction novel and cautionary tale about the dangers of totalitarianism.', '/images/1984.jpg', '1949-06-08'),
('Clean Code', 'Robert C. Martin', '978-0132350884', 'TECHNOLOGY', 'Prentice Hall', 39.99, 30, 4.6, 'A handbook of agile software craftsmanship.', '/images/cleancode.jpg', '2008-08-01'),
('Design Patterns', 'Gang of Four', '978-0201633610', 'TECHNOLOGY', 'Addison-Wesley', 49.99, 25, 4.4, 'Elements of reusable object-oriented software.', '/images/designpatterns.jpg', '1994-10-31'),
('The Alchemist', 'Paulo Coelho', '978-0062315007', 'FICTION', 'HarperOne', 16.99, 45, 4.3, 'A magical fable about following your dream.', '/images/alchemist.jpg', '1988-01-01'),
('Sapiens', 'Yuval Noah Harari', '978-0062316097', 'NON_FICTION', 'Harper', 18.99, 35, 4.5, 'A brief history of humankind.', '/images/sapiens.jpg', '2015-02-10'),
('Atomic Habits', 'James Clear', '978-0735211292', 'SELF_HELP', 'Avery', 16.99, 55, 4.8, 'Tiny changes, remarkable results.', '/images/atomichabits.jpg', '2018-10-16'),
('Dune', 'Frank Herbert', '978-0441013593', 'SCIENCE_FICTION', 'Ace', 9.99, 40, 4.6, 'Set on the desert planet Arrakis, a sweeping tale of politics, religion, and ecology.', '/images/dune.jpg', '1965-08-01'),
('The Pragmatic Programmer', 'David Thomas', '978-0135957059', 'TECHNOLOGY', 'Addison-Wesley', 44.99, 20, 4.7, 'Your journey to mastery.', '/images/pragmatic.jpg', '2019-09-13')
ON DUPLICATE KEY UPDATE title = VALUES(title);
