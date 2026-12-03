INSERT INTO calendar.calendar_info (id, number, calendar_status_id, calendar_visibility_id, title, description, location, image) VALUES
   (10, 10, 3, 1, 'Public activity', 'Activity description', 'Location', 'image.png'),
   (11, 11, 3, 2, 'Members activity', 'Activity description', 'Location', 'image.png'),
   (12, 12, 1, 1, 'Draft activity', 'Activity description', 'Location', 'image.png');

INSERT INTO calendar.calendar_dates (id, calendar_info_id, start_date, end_date) VALUES
   (101, 10, '2020-02-01T14:00:00', '2020-02-01T21:00:00'),
   (102, 11, '2020-02-02T14:00:00', '2020-02-02T21:00:00'),
   (103, 12, '2020-02-03T14:00:00', '2020-02-03T21:00:00');
