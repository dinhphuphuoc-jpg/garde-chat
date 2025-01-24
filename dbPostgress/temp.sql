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
