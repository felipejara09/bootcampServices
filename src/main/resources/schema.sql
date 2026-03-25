
CREATE TABLE bootcamps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(90) NOT NULL,
    launch_date DATE NOT NULL,
    duration INT NOT NULL
);

CREATE TABLE bootcamp_capabilities (
    bootcamp_id UUID NOT NULL,
    capability_id UUID NOT NULL,
    PRIMARY KEY (bootcamp_id, capability_id)
);

