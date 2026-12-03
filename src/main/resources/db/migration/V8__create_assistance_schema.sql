CREATE TABLE assistance.proposal_insights (
    id             UUID PRIMARY KEY,
    proposal_id    UUID        NOT NULL UNIQUE,
    project_id     UUID        NOT NULL,
    client_id      UUID        NOT NULL,
    student_id     UUID        NOT NULL,
    fit_score      INT         NOT NULL CHECK (fit_score BETWEEN 0 AND 100),
    fit_skills     INT         NOT NULL,
    fit_experience INT         NOT NULL,
    fit_rating     INT         NOT NULL,
    fit_price      INT         NOT NULL,
    fit_deadline   INT         NOT NULL,
    summary        VARCHAR(400),
    strengths      TEXT[]      NOT NULL DEFAULT '{}',
    concerns       TEXT[]      NOT NULL DEFAULT '{}',
    status         VARCHAR(20) NOT NULL,
    prompt_version VARCHAR(40),
    attempts       INT         NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_proposal_insights_project_fit ON assistance.proposal_insights (project_id, fit_score DESC);

CREATE TABLE assistance.proposal_feedback (
    id              UUID PRIMARY KEY,
    proposal_id     UUID         NOT NULL UNIQUE,
    student_id      UUID         NOT NULL,
    project_title   VARCHAR(120) NOT NULL,
    recommendations TEXT[]       NOT NULL DEFAULT '{}',
    prompt_version  VARCHAR(40)  NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_at      TIMESTAMPTZ  NOT NULL
);

CREATE TABLE assistance.assistant_usage (
    id            UUID PRIMARY KEY,
    user_id       UUID        NOT NULL,
    usage_date    DATE        NOT NULL,
    request_count INT         NOT NULL DEFAULT 0,
    daily_limit   INT         NOT NULL,
    version       BIGINT      NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,
    UNIQUE (user_id, usage_date)
);

-- Each call to the model without the text that was sent (Ley 29733).
CREATE TABLE assistance.ai_interactions (
    id             UUID PRIMARY KEY,
    user_id        UUID,
    feature        VARCHAR(30) NOT NULL,
    prompt_version VARCHAR(40) NOT NULL,
    model          VARCHAR(60),
    input_tokens   INT         NOT NULL,
    output_tokens  INT         NOT NULL,
    latency_ms     BIGINT      NOT NULL,
    outcome        VARCHAR(20) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_ai_interactions_created ON assistance.ai_interactions (created_at);
