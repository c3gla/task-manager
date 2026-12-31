ALTER TABLE tasks ADD CONSTRAINT description_not_blank CHECK
(length(trim(description)) > 0);