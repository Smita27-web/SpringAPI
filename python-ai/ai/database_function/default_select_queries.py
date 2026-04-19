"""
Default select queries for the database.
These queries are used to fetch data from various tables in the capital market schema.
"""
import os
import configparser



# Load config
config = configparser.ConfigParser()
config.read('config.ini')
db_conf = config['DATABASE']

schema_name = db_conf.get('schema') 
client_name = db_conf.get('client_name') # the is client name for featching data from client_llm_config table
# print(f"schema_name: {schema_name}")

tables = {
    'trading_order_details': db_conf.get('trading_order_details_table'),
    'equity_details': db_conf.get('equity_details_table'),
    'employee_details': db_conf.get('employee_details_table'),
    'client_details': db_conf.get('client_details_table'),
    'recording_details': db_conf.get('recording_details_table'),
    'call_order_details': db_conf.get('call_order_details_table'),
    'mismatch_threshold': db_conf.get('mismatch_threshold_table'),
    'mismatch_reasons': db_conf.get('mismatch_reasons_table'),
    'product_details': db_conf.get('product_details_table') ,
    'client_llm_config': db_conf.get('client_llm_config_table'),
    'recording_trade_link': db_conf.get('recording_trade_link_table'),
    'recording_batch': db_conf.get('recording_batch_table'),
}


# trading_order_select_query = f"""
#         select tod.trading_order_details_id,tod.client_key, tod.rm_id, concat(ed.first_name,' ',ed.last_name) as rm_name,
#         concat(cd.first_name,' ',cd.last_name) as client_name, 
#         LOWER(TRIM(eqd.instrument_name)) AS trading_order_instrument_name,
#         tod.quantity as trading_order_quantity, tod.price as trading_order_price,
#         tod.order_execution_time, rd.call_type,tod.transaction_type, tod.stop_loss, tod.order_Status, tod.target_price, 
#         eqd.product_details_id ,mt.price_threshold,mt.quantity_threshold, mt.time_threshold
# 	from {schema_name}.{tables['trading_order_details']} tod
# 	left join  {schema_name}.{tables['recording_details']} rd
# 	    on tod.trading_order_details_id=rd.trading_order_details_id
# 	left outer join {schema_name}.{tables['equity_details']} eqd
# 	    on tod.instrument_id=eqd.instrument_id
# 	left  outer join {schema_name}.{tables['employee_details']} ed
# 	    on tod.rm_id=ed.rm_id
# 	left outer join {schema_name}.{tables['client_details']} cd
# 	    on cd.client_key=tod.client_key
#     left outer join {schema_name}.{tables['mismatch_threshold']}  mt
# 	on mt.product_details_id=tod.product_details_id
# 	where rd.recording_flag is null;
#     """


call_order_select_query = f"""
        select cod.call_order_details_id,rd.client_key,rd.rm_id, concat(empd.first_name,' ',empd.last_name) as rm_name,
            concat(cd.first_name,' ',cd.last_name) as client_name,
            LOWER(TRIM(cod.extracted_instrument_name)) AS call_order_instrument_name
            ,cod.quantity as call_order_quantity, cod.price as call_order_price,cod.order_placed_time, 
            rd.call_type,cod.transaction_type, cod.stop_loss, cod.order_Status, cod.target_price
            , null as product_details_id 
        from {schema_name}.call_order_details  cod 
        inner join (select recording_name,client_key,rm_id,call_type from {schema_name}.recording_details  rd 
            where rd.recording_processed_flag is null) rd
            on cod.recording_name=rd.recording_name
        left  outer join  {schema_name}.employee_details empd
            on rd.rm_id=empd.rm_id
        left outer join {schema_name}.client_details  cd
            on rd.client_key=cd.client_key
        where cod.transaction_type in ('Buy', 'Sell');
    """
    
    
    
# call_order_select_query = f"""select cod.call_order_details_id,rd.client_key,rd.rm_id, concat(empd.first_name,' ',empd.last_name) as rm_name,
#             concat(cd.first_name,' ',cd.last_name) as client_name,
#             LOWER(TRIM(cod.extracted_instrument_name)) AS call_order_instrument_name
#             ,cod.quantity as call_order_quantity, cod.price as call_order_price,cod.order_placed_time, 
#             rd.call_type,cod.transaction_type, cod.stop_loss, cod.order_Status, cod.target_price
#             , null as product_details_id 
#         from callpluto_test.call_order_details  cod 
#         inner join (select recording_name,client_key,rm_id,call_type from callpluto_test.recording_details  rd 
#             where rd.recording_processed_flag is null) rd
#             on cod.recording_name=rd.recording_name
#         left  outer join  callpluto_test.employee_details empd
#             on rd.rm_id=empd.rm_id
#         left outer join callpluto_test.client_details cd
#             on rd.client_key=cd.client_key
#         where cod.transaction_type in ('Buy', 'Sell');
#         """

# equity_details_select_query = f"""
#             SELECT 
#                 eq.instrument_id, 
#                 LOWER(TRIM(eq.instrument_name)) AS instrument_name, 
#                 LOWER(TRIM(eq.nse_code)) AS nse_code,
#                 LOWER(TRIM(eq.bse_code)) AS bse_code
#             FROM 
#                 {schema_name}.{tables['equity_details']} eq;
#             """


# mismatch_reason_select_query = f"""
#     SELECT mismatch_reason_id, category, reason 
#     FROM {schema_name}.{tables['mismatch_reasons']}
#     WHERE is_active = 'Y';"""

# recording_details_select_query = f"""
#         SELECT client_id,rm_id,recording_details_id, recording_id, recording_name,  
#         recording_flag, start_time, end_time 
#         FROM {schema_name}.{tables['recording_details']};
#     """

# product_details_select_query=f"""
#         SELECT product_details_id, product_name FROM {schema_name}.{tables['product_details']}
#         """ 
# client_llm_config_select_query=f"""
#         SELECT client_llm_config_id,redpluto_client_name,llm_model_name,concurrency_limit,api_key
#         FROM {schema_name}.{tables['client_llm_config']} WHERE client_name = '{client_name}' AND is_active='Y'
#         """  

## here to start new data model new select query 







trading_order_select_query = f"""
    SELECT 
        tod.trading_order_details_id,
        tod.client_key, 
        tod.rm_id, 
        CONCAT(ed.first_name, ' ', ed.last_name) AS rm_name,
        CONCAT(cd.first_name, ' ', cd.last_name) AS client_name, 
        LOWER(TRIM(eqd.instrument_name)) AS trading_order_instrument_name,
        tod.quantity AS trading_order_quantity, 
        tod.price AS trading_order_price,
        tod.order_execution_time, 
        rd.call_type,
        tod.transaction_type, 
        tod.stop_loss, 
        tod.order_status, 
        tod.target_price, 
        eqd.product_details_id,
        mt.price_threshold,
        mt.quantity_threshold, 
        mt.time_threshold
    FROM {schema_name}.{tables['trading_order_details']} tod
    LEFT JOIN {schema_name}.{tables['recording_trade_link']} rtl
        ON tod.trading_order_details_id = rtl.trading_order_details_id
    LEFT JOIN {schema_name}.{tables['recording_details']} rd
        ON rtl.recording_id = rd.recording_id
    LEFT JOIN {schema_name}.{tables['equity_details']} eqd
        ON tod.instrument_id = eqd.instrument_id
    LEFT JOIN {schema_name}.{tables['employee_details']} ed
        ON tod.rm_id = ed.rm_id
    LEFT JOIN {schema_name}.{tables['client_details']} cd
        ON cd.client_key= tod.client_key
    LEFT JOIN {schema_name}.{tables['mismatch_threshold']} mt
        ON mt.product_details_id = tod.product_details_id
    WHERE rd.recording_processed_flag IS NULL;
"""




# this query is to fetch data from equity_details table
equity_details_select_query = f"""
            SELECT 
                eq.instrument_id, 
                LOWER(TRIM(eq.instrument_name)) AS instrument_name, 
                LOWER(TRIM(eq.nse_code)) AS nse_code,
                eq.bse_code AS bse_code
            FROM 
                {schema_name}.{tables['equity_details']} eq;
            """ 

# this query is to fetch data from mismatch_reasons table
mismatch_reason_select_query = f"""
    SELECT mismatch_reason_id, category, reason 
    FROM {schema_name}.{tables['mismatch_reasons']}
    WHERE is_active = 'Y';"""


# this query is to fetch data from product_details table
product_details_select_query=f"""
        SELECT product_details_id, product_name FROM {schema_name}.{tables['product_details']}
        """ 

# this query is to fetch data from client_llm_config table
client_llm_config_select_query=f"""
        SELECT client_llm_config_id,redpluto_client_name,llm_model_name,concurrency_limit,api_key
        FROM {schema_name}.{tables['client_llm_config']} WHERE redpluto_client_name = '{client_name}' AND is_active='Y'
        """  

recording_details_select_query = f"""
        SELECT recording_id, batch_id, client_key, rm_id, recording_name, recording_processed_flag, recording_name, start_time, end_time
        FROM {schema_name}.{tables['recording_details']};
    """

#this query help to fetch data from batch_table
batch_select_query = f"""
        SELECT batch_id,created_date
        FROM {schema_name}.{tables['recording_batch']};
    """ 
   