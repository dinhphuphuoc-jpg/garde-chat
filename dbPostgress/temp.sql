alter table openai_assistant RENAME COLUMN openai_instructions to instructions;
alter table openai_assistant RENAME COLUMN openai_description to description;
alter table openai_assistant RENAME COLUMN openai_model to llm_model;
alter table openai_assistant RENAME COLUMN openai_name to name;
alter table openai_assistant DROP COLUMN openai_created_at;
alter table openai_assistant DROP COLUMN openai_file_ids;
alter table openai_assistant DROP COLUMN openai_metadata;
alter table openai_assistant DROP COLUMN openai_object;
alter table openai_assistant DROP COLUMN openai_tools;
alter table openai_assistant DROP COLUMN openai_vector_store_id;
alter table openai_assistant RENAME TO ai_assistant;
alter table openai_assistant_aud RENAME TO ai_assistant_aud;

drop table openai_asset_aud;
drop table openai_asset;
drop table openai_thread_log;

alter table chatbot_knowledge DROP COLUMN openai_bytes;
alter table chatbot_knowledge DROP COLUMN openai_created_at;
alter table chatbot_knowledge DROP COLUMN openai_file_id;
alter table chatbot_knowledge DROP COLUMN openai_file_name;
alter table chatbot_knowledge DROP COLUMN openai_purpose;
alter table chatbot_knowledge DROP COLUMN synchronized_with_openai;
alter table chatbot_knowledge DROP COLUMN local_only;




-- changing from numeric ids to string IDs

-- nuke all foreign keys
-- DO $$
--     DECLARE
--         fk_record RECORD;
--     BEGIN
--         -- Loop through all foreign key constraints in the database
--         FOR fk_record IN
--             SELECT conname AS constraint_name,
--                    conrelid::regclass AS table_name
--             FROM pg_constraint
--             WHERE contype = 'f'  -- 'f' indicates foreign key constraints
--             LOOP
--                 -- Dynamically drop each foreign key constraint
--                 EXECUTE format('ALTER TABLE %I DROP CONSTRAINT %I', fk_record.table_name, fk_record.constraint_name);
--             END LOOP;
--     END $$;


-- nuke all identity
-- alter table chatbot
--     alter column id drop identity;

-- alter table chatbot_user
--     alter column id drop identity;
--
-- alter table user_role
--     alter column id drop identity;

-- alter table chatbot_custodian
--     alter column id drop identity;



-- alter the table column to varchar
-- alter table chatbot
--     alter column id type varchar(255) using id::varchar(255);

-- alter table chatbot_user
--     alter column id type varchar(255) using id::varchar(255);
--
-- alter table user_role
--     alter column id type varchar(255) using id::varchar(255);

-- alter table chatbot_custodian
--     alter column id type varchar(255) using id::varchar(255);

--
-- alter table ai_assistant
--     alter column chatbot_id type varchar(255) using chatbot_id::varchar(255);
--
-- alter table chatbot_knowledge
--     alter column chatbot_id type varchar(255) using chatbot_id::varchar(255);
--
-- alter table chatbot_media
--     alter column chatbot_id type varchar(255) using chatbot_id::varchar(255);
--
-- alter table chatbot_session
--     alter column chatbot_id type varchar(255) using chatbot_id::varchar(255);
--
-- alter table chatbot_custodian
--     alter column chatbot_id type varchar(255) using chatbot_id::varchar(255);
--
-- alter table chatbot_custodian
--     alter column user_id type varchar(255) using user_id::varchar(255);
--
-- alter table user_role
--     alter column user_id type varchar(255) using user_id::varchar(255);

