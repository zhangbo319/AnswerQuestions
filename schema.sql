SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS feishu_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  open_id VARCHAR(128) NOT NULL,
  user_id VARCHAR(128) DEFAULT NULL,
  union_id VARCHAR(128) DEFAULT NULL,
  tenant_key VARCHAR(128) NOT NULL,
  name VARCHAR(128) NOT NULL,
  employee_no VARCHAR(64) DEFAULT NULL,
  primary_department_id VARCHAR(128) DEFAULT NULL,
  primary_department_name VARCHAR(128) DEFAULT NULL,
  department_path_snapshot VARCHAR(1000) DEFAULT NULL,
  mobile VARCHAR(64) DEFAULT NULL,
  email VARCHAR(128) DEFAULT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_open_id (open_id),
  KEY idx_tenant_user_id (tenant_key, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL,
  password VARCHAR(255) NOT NULL,
  nickname VARCHAR(128) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  super_admin TINYINT NOT NULL DEFAULT 0,
  last_login_time DATETIME DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_name VARCHAR(128) NOT NULL,
  role_key VARCHAR(64) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sys_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sys_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  parent_id BIGINT NOT NULL DEFAULT 0,
  menu_name VARCHAR(128) NOT NULL,
  menu_type VARCHAR(32) NOT NULL,
  route_path VARCHAR(255) DEFAULT NULL,
  component_path VARCHAR(255) DEFAULT NULL,
  perm_key VARCHAR(128) DEFAULT NULL,
  icon VARCHAR(64) DEFAULT NULL,
  visible TINYINT NOT NULL DEFAULT 1,
  status TINYINT NOT NULL DEFAULT 1,
  sort_no INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sys_user_role (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  KEY idx_sys_user_role_role_id (role_id),
  CONSTRAINT fk_sys_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_sys_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sys_role_menu (
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, menu_id),
  KEY idx_sys_role_menu_menu_id (menu_id),
  CONSTRAINT fk_sys_role_menu_role FOREIGN KEY (role_id) REFERENCES sys_role(id),
  CONSTRAINT fk_sys_role_menu_menu FOREIGN KEY (menu_id) REFERENCES sys_menu(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS dict_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(64) NOT NULL,
  name VARCHAR(64) NOT NULL,
  sort_no INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  remark VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS import_job (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  file_name VARCHAR(255) NOT NULL,
  file_type VARCHAR(16) NOT NULL,
  bank_name VARCHAR(128) NOT NULL,
  bank_type VARCHAR(32) NOT NULL,
  file_content LONGBLOB DEFAULT NULL,
  retry_from_job_id BIGINT DEFAULT NULL,
  retry_count INT NOT NULL DEFAULT 0,
  job_status VARCHAR(32) NOT NULL DEFAULT 'processing',
  total_rows INT NOT NULL DEFAULT 0,
  success_rows INT NOT NULL DEFAULT 0,
  failed_rows INT NOT NULL DEFAULT 0,
  started_at DATETIME DEFAULT NULL,
  finished_at DATETIME DEFAULT NULL,
  created_by BIGINT DEFAULT NULL,
  KEY idx_job_status (job_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS import_job_error (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  job_id BIGINT NOT NULL,
  row_no INT NOT NULL,
  column_name VARCHAR(64) DEFAULT NULL,
  error_message VARCHAR(1000) NOT NULL,
  KEY idx_job_id (job_id),
  CONSTRAINT fk_import_job_error_job FOREIGN KEY (job_id) REFERENCES import_job(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS question_bank (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bank_name VARCHAR(128) NOT NULL,
  bank_type VARCHAR(32) NOT NULL,
  source_type VARCHAR(32) NOT NULL,
  import_job_id BIGINT DEFAULT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_import_job_id (import_job_id),
  CONSTRAINT fk_question_bank_import_job FOREIGN KEY (import_job_id) REFERENCES import_job(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS question_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bank_id BIGINT NOT NULL,
  question_type VARCHAR(32) NOT NULL,
  stem TEXT NOT NULL,
  correct_answer TEXT DEFAULT NULL,
  analysis TEXT DEFAULT NULL,
  score INT DEFAULT NULL,
  category_id BIGINT DEFAULT NULL,
  required_flag TINYINT NOT NULL DEFAULT 1,
  sort_no INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_bank_id (bank_id),
  KEY idx_category_id (category_id),
  KEY idx_question_type (question_type),
  CONSTRAINT fk_question_item_bank FOREIGN KEY (bank_id) REFERENCES question_bank(id),
  CONSTRAINT fk_question_item_category FOREIGN KEY (category_id) REFERENCES dict_category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS question_option (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  question_id BIGINT NOT NULL,
  option_key VARCHAR(8) NOT NULL,
  option_text TEXT NOT NULL,
  sort_no INT NOT NULL DEFAULT 0,
  KEY idx_question_id (question_id),
  CONSTRAINT fk_question_option_question FOREIGN KEY (question_id) REFERENCES question_item(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exam_paper (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  paper_name VARCHAR(128) NOT NULL,
  paper_mode VARCHAR(32) NOT NULL,
  duration_minutes INT DEFAULT NULL,
  total_score INT DEFAULT NULL,
  pass_score INT DEFAULT NULL,
  version_no INT NOT NULL DEFAULT 1,
  publish_status VARCHAR(32) NOT NULL DEFAULT 'draft',
  random_seed VARCHAR(64) DEFAULT NULL,
  published_at DATETIME DEFAULT NULL,
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_publish_status (publish_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exam_paper_rule (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  paper_id BIGINT NOT NULL,
  source_bank_id BIGINT NOT NULL,
  question_type VARCHAR(32) NOT NULL,
  question_count INT NOT NULL,
  expected_score INT DEFAULT NULL,
  sort_no INT NOT NULL DEFAULT 0,
  KEY idx_paper_id (paper_id),
  CONSTRAINT fk_exam_paper_rule_paper FOREIGN KEY (paper_id) REFERENCES exam_paper(id),
  CONSTRAINT fk_exam_paper_rule_bank FOREIGN KEY (source_bank_id) REFERENCES question_bank(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exam_paper_question (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  paper_id BIGINT NOT NULL,
  rule_id BIGINT DEFAULT NULL,
  source_question_id BIGINT DEFAULT NULL,
  question_type VARCHAR(32) NOT NULL,
  stem_snapshot TEXT NOT NULL,
  correct_answer_snapshot TEXT DEFAULT NULL,
  analysis_snapshot TEXT DEFAULT NULL,
  score_snapshot INT DEFAULT NULL,
  category_name_snapshot VARCHAR(64) DEFAULT NULL,
  required_flag TINYINT NOT NULL DEFAULT 1,
  default_sort_no INT NOT NULL DEFAULT 0,
  KEY idx_paper_id (paper_id),
  CONSTRAINT fk_exam_paper_question_paper FOREIGN KEY (paper_id) REFERENCES exam_paper(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exam_paper_question_option (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  paper_question_id BIGINT NOT NULL,
  option_key VARCHAR(8) NOT NULL,
  option_text TEXT NOT NULL,
  sort_no INT NOT NULL DEFAULT 0,
  KEY idx_paper_question_id (paper_question_id),
  CONSTRAINT fk_exam_paper_question_option FOREIGN KEY (paper_question_id) REFERENCES exam_paper_question(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exam_paper_publish_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  paper_id BIGINT NOT NULL,
  version_no INT DEFAULT NULL,
  publish_status VARCHAR(32) NOT NULL,
  random_seed VARCHAR(64) DEFAULT NULL,
  publish_time DATETIME DEFAULT NULL,
  summary_snapshot LONGTEXT DEFAULT NULL,
  result_snapshot LONGTEXT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_paper_id (paper_id),
  CONSTRAINT fk_exam_paper_publish_history_paper FOREIGN KEY (paper_id) REFERENCES exam_paper(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exam_session (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  paper_id BIGINT NOT NULL,
  session_name VARCHAR(128) NOT NULL,
  session_code VARCHAR(64) NOT NULL,
  bg_type VARCHAR(16) DEFAULT NULL,
  bg_value VARCHAR(1000) DEFAULT NULL,
  enable_h5_entry TINYINT NOT NULL DEFAULT 0,
  enable_sse_trial_mode TINYINT NOT NULL DEFAULT 0,
  status VARCHAR(32) NOT NULL DEFAULT 'draft',
  manual_closed_flag TINYINT NOT NULL DEFAULT 0,
  publish_time DATETIME DEFAULT NULL,
  close_time DATETIME DEFAULT NULL,
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_session_code (session_code),
  KEY idx_paper_id (paper_id),
  CONSTRAINT fk_exam_session_paper FOREIGN KEY (paper_id) REFERENCES exam_paper(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exam_session_receiver (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  receive_status VARCHAR(32) NOT NULL DEFAULT 'pending',
  card_message_id VARCHAR(128) DEFAULT NULL,
  receive_time DATETIME DEFAULT NULL,
  send_error_message VARCHAR(255) DEFAULT NULL,
  send_error_code INT DEFAULT NULL,
  answer_status VARCHAR(32) NOT NULL DEFAULT 'not_started',
  last_enter_time DATETIME DEFAULT NULL,
  UNIQUE KEY uk_session_user (session_id, user_id),
  KEY idx_user_id (user_id),
  CONSTRAINT fk_exam_session_receiver_session FOREIGN KEY (session_id) REFERENCES exam_session(id),
  CONSTRAINT fk_exam_session_receiver_user FOREIGN KEY (user_id) REFERENCES feishu_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS session_receiver_send_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  receiver_id BIGINT NOT NULL,
  user_id BIGINT DEFAULT NULL,
  operation_type VARCHAR(64) NOT NULL,
  success_flag TINYINT DEFAULT NULL,
  error_code INT DEFAULT NULL,
  raw_error_code VARCHAR(64) DEFAULT NULL,
  error_message VARCHAR(255) DEFAULT NULL,
  card_message_id VARCHAR(128) DEFAULT NULL,
  batch_no VARCHAR(64) DEFAULT NULL,
  content_json TEXT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_session_receiver_created (session_id, receiver_id, created_at),
  CONSTRAINT fk_session_receiver_send_log_receiver FOREIGN KEY (receiver_id) REFERENCES exam_session_receiver(id),
  CONSTRAINT fk_session_receiver_send_log_user FOREIGN KEY (user_id) REFERENCES feishu_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS answer_sheet (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  paper_id BIGINT NOT NULL,
  receiver_id BIGINT DEFAULT NULL,
  user_id BIGINT DEFAULT NULL,
  entry_type VARCHAR(16) NOT NULL DEFAULT 'feishu',
  h5_name VARCHAR(64) DEFAULT NULL,
  h5_mobile VARCHAR(32) DEFAULT NULL,
  interactive_mode TINYINT NOT NULL DEFAULT 0,
  current_question_index INT NOT NULL DEFAULT 0,
  start_time DATETIME DEFAULT NULL,
  submit_time DATETIME DEFAULT NULL,
  deadline_time DATETIME DEFAULT NULL,
  submit_type VARCHAR(32) DEFAULT NULL,
  sheet_status VARCHAR(32) NOT NULL DEFAULT 'not_started',
  objective_score INT NOT NULL DEFAULT 0,
  subjective_score INT NOT NULL DEFAULT 0,
  final_score INT NOT NULL DEFAULT 0,
  pass_flag TINYINT DEFAULT NULL,
  current_version INT NOT NULL DEFAULT 1,
  question_order_snapshot TEXT DEFAULT NULL,
  option_order_snapshot TEXT DEFAULT NULL,
  UNIQUE KEY uk_sheet_session_user (session_id, user_id),
  KEY idx_receiver_id (receiver_id),
  CONSTRAINT fk_answer_sheet_session FOREIGN KEY (session_id) REFERENCES exam_session(id),
  CONSTRAINT fk_answer_sheet_paper FOREIGN KEY (paper_id) REFERENCES exam_paper(id),
  CONSTRAINT fk_answer_sheet_receiver FOREIGN KEY (receiver_id) REFERENCES exam_session_receiver(id),
  CONSTRAINT fk_answer_sheet_user FOREIGN KEY (user_id) REFERENCES feishu_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS answer_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sheet_id BIGINT NOT NULL,
  paper_question_id BIGINT NOT NULL,
  question_type VARCHAR(32) NOT NULL,
  question_sort_no INT NOT NULL DEFAULT 0,
  user_answer TEXT DEFAULT NULL,
  auto_score INT NOT NULL DEFAULT 0,
  manual_score INT NOT NULL DEFAULT 0,
  final_score INT NOT NULL DEFAULT 0,
  correct_flag TINYINT DEFAULT NULL,
  answered_at DATETIME DEFAULT NULL,
  KEY idx_sheet_id (sheet_id),
  KEY idx_paper_question_id (paper_question_id),
  CONSTRAINT fk_answer_item_sheet FOREIGN KEY (sheet_id) REFERENCES answer_sheet(id),
  CONSTRAINT fk_answer_item_paper_question FOREIGN KEY (paper_question_id) REFERENCES exam_paper_question(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS subjective_score_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  answer_item_id BIGINT NOT NULL,
  reviewer_id BIGINT NOT NULL,
  score INT NOT NULL,
  comment_text VARCHAR(1000) DEFAULT NULL,
  review_round INT NOT NULL DEFAULT 1,
  effective_flag TINYINT NOT NULL DEFAULT 1,
  scored_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_answer_item_id (answer_item_id),
  KEY idx_effective_flag (effective_flag),
  CONSTRAINT fk_subjective_score_answer_item FOREIGN KEY (answer_item_id) REFERENCES answer_item(id),
  CONSTRAINT fk_subjective_score_reviewer FOREIGN KEY (reviewer_id) REFERENCES feishu_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS report_export_job (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  export_type VARCHAR(32) NOT NULL,
  filter_json TEXT DEFAULT NULL,
  file_url VARCHAR(1000) DEFAULT NULL,
  job_status VARCHAR(32) NOT NULL DEFAULT 'processing',
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  finished_at DATETIME DEFAULT NULL,
  KEY idx_session_id (session_id),
  CONSTRAINT fk_report_export_job_session FOREIGN KEY (session_id) REFERENCES exam_session(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exam_operation_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT DEFAULT NULL,
  paper_id BIGINT DEFAULT NULL,
  operator_id BIGINT DEFAULT NULL,
  operation_type VARCHAR(64) NOT NULL,
  target_type VARCHAR(64) NOT NULL,
  target_id BIGINT DEFAULT NULL,
  success_flag TINYINT DEFAULT NULL,
  error_code INT DEFAULT NULL,
  error_message VARCHAR(255) DEFAULT NULL,
  card_message_id VARCHAR(128) DEFAULT NULL,
  content_json TEXT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_session_id (session_id),
  KEY idx_paper_id (paper_id),
  CONSTRAINT fk_exam_operation_log_operator FOREIGN KEY (operator_id) REFERENCES feishu_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS answer_access_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sheet_id BIGINT DEFAULT NULL,
  session_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  event_type VARCHAR(32) NOT NULL,
  ip VARCHAR(64) DEFAULT NULL,
  device_info VARCHAR(512) DEFAULT NULL,
  user_agent VARCHAR(1000) DEFAULT NULL,
  reject_reason VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_sheet_id (sheet_id),
  KEY idx_session_user (session_id, user_id),
  CONSTRAINT fk_answer_access_log_sheet FOREIGN KEY (sheet_id) REFERENCES answer_sheet(id),
  CONSTRAINT fk_answer_access_log_session FOREIGN KEY (session_id) REFERENCES exam_session(id),
  CONSTRAINT fk_answer_access_log_user FOREIGN KEY (user_id) REFERENCES feishu_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET FOREIGN_KEY_CHECKS = 1;
