CREATE TABLE exit_load_details (
    isin VARCHAR(255) NOT NULL PRIMARY KEY,
    fund_name VARCHAR(255),
    exit_load_time VARCHAR(255)
);

INSERT INTO exit_load_details (isin, fund_name, exit_load_time)
VALUES ('INF179K01WN9', 'HDFC INDEX S&P BSE SENSEX FUND - DIRECT PLAN', '1');