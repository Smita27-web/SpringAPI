# from ai.database_function.tableconfig import schema_name 
import pandas as pd
import os
import numpy as np
import pandas as pd
import configparser
from utils.logger import get_logger
from .dataframe_operations import prepare_data_for_postgres_insert
from .insert_operations import insert_data_into_table

logger = get_logger(__name__)
# prepare query and data for insertion into the tables
# Load config
config = configparser.ConfigParser()
config.read(os.path.join(os.path.dirname(__file__), '../../config.ini'))
db_conf = config['DATABASE']
client_name = db_conf.get('client_name')
schema_name = db_conf.get('schema')

tables = {
    'recording_details': db_conf.get('recording_details_table'),
    'employee_details': db_conf.get('employee_details_table'),
    'department': db_conf.get('department_table'),
    'client_details': db_conf.get('client_details_table'),
    'location': db_conf.get('location_table'),
    'trading_order_details': db_conf.get('trading_order_details_table'),
    'equity_details': db_conf.get('equity_details_table'),
    'product': db_conf.get('product_table'),
    'csat_score': db_conf.get('csat_score_table'),
    'processing_jobs': db_conf.get('processing_jobs_table'),
    'order_records': db_conf.get('order_records_table'),
    'mismatch_threshold': db_conf.get('mismatch_threshold_table'),
    'call_order_details': db_conf.get('call_order_details_table'),
    'miss_business_opportunity': db_conf.get('miss_business_opportunity_table'),
    'qa_validation_output': db_conf.get('qa_validation_output_table'),
    'recording_audit': db_conf.get('recording_audit'),
    'client_llm_config': db_conf.get('client_llm_config_table'),
    'recording_batch': db_conf.get('recording_batch_table'),
}

def prepare_arguments_for_inserting_data_into_table(raw_df, table_name, query):
    # schema_name = "capital_market" removes as we using dynamic
    
    # 1) Prepare the insert query
    if table_name == tables['call_order_details']:
        insert_query = f"""
            INSERT INTO {schema_name}.{table_name}(
                    recording_name,
                    extracted_instrument_name,
                    quantity,
                    price,
                    transaction_type,
                    order_status,
                    stop_loss,
                    target_price,
                    order_placed_time
            ) VALUES %s
        """
        # 3) Validate & select
        required = [
                    "recording_name",
                    "extracted_instrument_name",
                    "quantity",
                    "price",
                    "transaction_type",
                    "order_status",
                    "stop_loss",
                    "target_price",
                    "order_placed_time",
                    ]
        logger.info(f"PREPARE_QUERY.PY : Preparing query for {table_name} with columns: {required}")
        
        data_p = prepare_data_for_postgres_insert(raw_df, required)
        # logger.info(f"PREPARE_QUERY.PY : Data prepared for insertion is {data_p}")
        
        # Check if all required columns are present in the DataFrame
        missing = set(required) - set(raw_df.columns)
        logger.info(f"PREPARE_QUERY.PY : Missing columns in DataFrame: {missing}")
        # If any required columns are missing, raise a KeyError
        if missing:
            raise KeyError(f"PREPARE_QUERY.PY : DataFrame missing columns in call_order_details: {missing}")
        
        # Select only the required columns
        df_sel = raw_df[required].copy()

        # 4) Normalize NaNs to None
        df_sel = df_sel.where(pd.notna(df_sel), None)

        logger.info(f"PREPARE_QUERY.PY : Data prepared for insertion into {table_name}")
        return insert_query, data_p


    elif table_name == tables['qa_validation_output']:
        insert_query = f"""
        INSERT INTO {schema_name}.{tables['qa_validation_output']} (
            trading_order_details_id, call_order_details_id, rm_name, client_name, instrument_name, 
            call_type_from_recording,call_type_from_trading_order, transaction_type_from_recording,transaction_type_from_trading_order,
            call_order_quantity, trading_order_quantity, 
            call_order_price, trading_order_price, order_placed_time, order_execution_time, 
            qty_difference, qty_threshold, qty_qa_status, qty_mismatch_reason_id, 
            price_difference, price_threshold, price_qa_status, price_mismatch_reason_id, time_difference,
            time_threshold, time_qa_status, time_mismatch_reason_id, final_qa_status
        ) VALUES %s;
    """
        # 3) Validate & select
        required = [
            "trading_order_details_id", "call_order_details_id", "rm_name", "client_name", "instrument_name", 
            "call_type_from_recording","call_type_from_trading_order", "transaction_type_from_recording", "transaction_type_from_trading_order",
            "call_order_quantity","trading_order_quantity", 
            "call_order_price", "trading_order_price", "order_placed_time", "order_execution_time", 
            "qty_difference", "qty_threshold", "qty_qa_status", "qty_mismatch_reason_id", 
            "price_difference","price_threshold", "price_qa_status", "price_mismatch_reason_id", "time_difference",
            "time_threshold", "time_qa_status", "time_mismatch_reason_id", "final_qa_status"
        ]

        # Prepare the query based on the table name and columns
        final_df = raw_df.replace({np.nan: None, pd.NaT: None})
        
        # Convert DataFrame to list of tuples for insertion
        final_data = final_df.values.tolist()
        
        # Check if all required columns are present in the DataFrame
        missing = set(required) - set(raw_df.columns)
        # If any required columns are missing, raise a KeyError
        if missing:
            raise KeyError(f"PREPARE_QUERY.PY : DataFrame missing columns in qa_validation_output: {missing}")
        
        return insert_query, final_data
        
    elif table_name == tables['miss_business_opportunity']:
        pass
    

def prepare_arguments_for_fetch_data_from_table(table_name,filter_condition):
    """Prepare the SQL query to fetch recording_id, client_id, and rm_id from the specified table based on the filter condition.
    Args:
        table_name (str): The name of the table to fetch data from.
        filter_condition (str): The condition to filter the records.
    Returns:
        str: The prepared SQL query.
    """
    query=""
    try:
        # Prepare the query based on the table name and filter condition
        if table_name==tables['recording_details']:
            recording_name=filter_condition
            query=f"""
                SELECT recording_id, client_id, rm_id
                FROM {schema_name}.{table_name}
                WHERE recording_name = '{recording_name}';
            """
        print("PREPARE_QUERY.PY : Query for recording_id, client_id, rm_id prepared successfully")
        # If the query is successfully prepared, return it
        return query
    except Exception as e:
        print("PREPARE_QUERY.PY : Error in preparing query for recording_id, client_id, rm_id:", e)
    
def prepare_query_for_recording_token_usage(table_name, data):
    try:
        if table_name != tables['recording_audit']:
            logger.error(f"Invalid table name {table_name} for recording token usage.")
            return

        insert_query_for_recording_token = f"""
        INSERT INTO {schema_name}.{tables['recording_audit']} 
        (recording_id, client_llm_config_id, recording_name, api1_tokens, api2_tokens, api1_words, api2_words)
        VALUES %s
        """
        logger.info(f"PREPARE_QUERY.PY : Preparing query to insert recording audit into {insert_query_for_recording_token}")
        insert_data_into_table(insert_query_for_recording_token, data, table_name, args_value='true')
        logger.info("Insert query for recording audit executed successfully.")

    except Exception as e:
        logger.error(f"Error inserting recording audit: {e}")

def prepare_query_for_recording_batch(table_name, data):
    try:
        if table_name != tables['recording_batch']:
            logger.error(f"Invalid table name {table_name} for recording batch.")
            return

        logger.info(f"PREPARE_QUERY.PY : Preparing query to insert recording batch into {table_name}")
        logger.info(f"PREPARE_QUERY.PY : data is {data}")
        
        insert_query_for_recording_batch = f"""
            INSERT INTO {schema_name}.{tables['recording_batch']} (created_date)
            VALUES (%s)
        """
        logger.info(f"PREPARE_QUERY.PY : Insert query for recording batch is {insert_query_for_recording_batch}")
        
        insert_data_into_table(insert_query_for_recording_batch, data, table_name, args_value='true')
        logger.info("Insert query for recording batch executed successfully.")

    except Exception as e:
        logger.error(f"Error inserting recording batch: {e}")


def prepare_query_for_client_llm_config(table_name, data):
    try:
        if table_name != "client_llm_config":
            logger.error(f"Invalid table name {table_name} for client LLM config.")
            return

        logger.info(f"PREPARE_QUERY.PY : Preparing query to update client LLM config in {table_name}")
        logger.info(f"PREPARE_QUERY.PY : data is {data}")
        
        update_query_for_client_llm_config = f"""
    UPDATE {schema_name}.client_llm_config
    SET api_key = %s, updated_date = NOW()
    WHERE client_name = '{client_name}'AND api_key IS NULL;
"""
        logger.info(f"PREPARE_QUERY.PY : Update query for client LLM config is {update_query_for_client_llm_config}")
        
        insert_data_into_table(update_query_for_client_llm_config, data, table_name, args_value='true')
        logger.info("Update query for client LLM config executed successfully.")

    except Exception as e:
        logger.error(f"Error updating client LLM config: {e}")

