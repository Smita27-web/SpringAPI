import pandas as pd
import os
import time
import concurrent.futures
from utils.logger import get_logger
from collections import deque
from threading import Lock
# --- Assuming these imports are correct based on your project structure ---
from cryptography.fernet import Fernet
from db.config import GEMINI_API_KEY, COMPLETE_FOLDER
from ai.ai_operations import get_stock_data, transcribe_audio
from ai.database_function.default_select_queries import recording_details_select_query, product_details_select_query, client_llm_config_select_query,mismatch_reason_select_query,equity_details_select_query,trading_order_select_query,batch_select_query
from ai.database_function.fetch_data_from_table import get_data_from_table
from .get_dataframe_from_db import mark_recording_flag
from ai.database_operations import get_match_and_mismatch_df
from ai.utils import add_times_to_start, convert_llm_response_to_dataframe, move_file_to_complete_folder
from ai.database_function.prepare_query import prepare_arguments_for_inserting_data_into_table, prepare_query_for_recording_token_usage, prepare_query_for_client_llm_config, prepare_query_for_recording_batch
from ai.database_function.insert_operations import insert_data_into_table
from ai.database_function.ai_database_operations import insert_data_into_aps_and_mbo
from ai.ai_function.ai_audio_operations import validate_audio_files
from ai.utils import get_or_create_secret_key
#from ai.aiconfig import llm_module

# loogging setup
logger = get_logger(__name__)

#================================================================================================================= Validate if upload directory exists
def validate_if_upload_directory_exists(audio_files):
    '''
    validate if upload directory exists
    '''
    try:
        if audio_files:
                upload_dir = os.path.dirname(audio_files[0])
                print(f"PROCESS_AUDIO.PY: Upload directory: {upload_dir}")
        else:
            print("No audio files found")
    except Exception as e:
        print(f"PROCESS_AUDIO.PY: Error when checking upload directory: {str(e)}")


#================================================================================================================== Validate if file exists

def validate_if_file_exists(audio_files):
    """validate if file exists

    Args:
        audio_files (_type_): _description_
    """
    try:
        audio_exists_count = 0
        for i, audio_file in enumerate(audio_files):
                print("PROCESS_AUDIO.PY: Processing audio file in for loop:", audio_file)

                # Check if audio file exists
                if os.path.exists(audio_file):
                    audio_exists_count += 1
                else:
                    logger.warning(f"PROCESS_AUDIO.PY: Audio file does NOT exist: {audio_file}")
                    continue  # Skip to the next iteration if the file doesn't exist
                # If the file exists, print the file name
                logger.info(f"PROCESS_AUDIO.PY: Audio file exists and will be processed: {audio_file}")
                print(f"{'='*80}\n")
                print(f"PROCESS_AUDIO.PY: File name - {audio_file}")
    
    except Exception as e:
        print(f"PROCESS_AUDIO.PY: Error when checking files: {str(e)}")



#================================================================================================================== Get the recording file

def get_the_recording_file(audio_file, recording_details_df):
    try:
        """
        Get the recording file from the list of audio files.
        This function checks if the audio files list is not empty and returns the first audio file.
        
        Args:
            audio_files (list): List of audio files to process.
        
        Returns:
            audio_file (str): Audio file path.
            recording_name_without_ext (str): Recording name without file extension.
            recording_flag (bool): Flag indicating if the recording has been processed.
            start_time (str): Start time of the recording.
        """
        # Extract recording name
        recording_name = os.path.basename(audio_file)
        # Remove file extension from recording name
        recording_name_without_ext = os.path.splitext(recording_name)[0]
        
        # Get the start time and recording flag from the recording details DataFrame
        matching_row = recording_details_df[recording_details_df['recording_name'] == recording_name_without_ext]
        
        # Get the recording flag and start time
        if not matching_row.empty:
            recording_flag = matching_row.iloc[0]['recording_flag'] # Get the recording flag
            start_time = matching_row.iloc[0]['start_time'] # Get the start time
        
        return audio_file, recording_name_without_ext, recording_flag, start_time
        
    except Exception as e:
        print(f"PROCESS_AUDIO.PY: Error when getting the recording file: {str(e)}") 


#================================================================================================================== Transcribe Audio Function
class APIRateLimiter:
    """A thread-safe class to enforce a limit on API calls over a time period."""
    def __init__(self, max_calls, period_seconds):
        self.max_calls = max_calls
        self.period = period_seconds
        self.timestamps = deque()
        self.lock = Lock()
        logger.info(f"Rate limiter initialized for {max_calls} calls per {period_seconds} seconds.")

    def wait_for_slot(self):
        """Blocks until a slot is available for an API call."""
        while True:
            with self.lock:
                current_time = time.monotonic()
                
                while self.timestamps and self.timestamps[0] <= current_time - self.period:
                    self.timestamps.popleft()
                
                if len(self.timestamps) < self.max_calls:
                    self.timestamps.append(current_time)
                    return

            with self.lock:
                if self.timestamps:
                    wait_duration = (self.timestamps[0] + self.period) - time.monotonic()
                else: 
                    wait_duration = 0

            if wait_duration > 0:
                time.sleep(wait_duration + 0.01)

#==================================================================================================================
# Transcribe Audio Function (Uses rate limiter)
def transcribe_audio_file(audio_file, start_time, recording_name_without_ext, product_name_list, limiter, llm_model_name, llm_model_api_key, client_llm_config_id, recording_id):
    """Transcribes and analyzes audio, respecting API rate limits."""
    try:
        limiter.wait_for_slot()
        logger.info(f"RATE_LIMITER: Slot acquired for transcribe_audio on {recording_name_without_ext}")
        audio_transcription, apil_token_count, total_word_count_on_apicall_1 = transcribe_audio(audio_file,llm_model_name, llm_model_api_key)

        limiter.wait_for_slot()
        logger.info(f"RATE_LIMITER: Slot acquired for get_stock_data on {recording_name_without_ext}")
        response, api2_token_count, total_word_count_on_apicall_2 = get_stock_data(recording_name_without_ext, audio_transcription, start_time, product_name_list,llm_model_name, llm_model_api_key)
        logger.info(f"AI_OPERATIONS.PY: RAW DATA CREATED for {recording_name_without_ext}")

        total_token_data = [(recording_id, client_llm_config_id, recording_name_without_ext, apil_token_count, api2_token_count, total_word_count_on_apicall_1, total_word_count_on_apicall_2)]

        raw_df = convert_llm_response_to_dataframe(response,audio_transcription, recording_name_without_ext)
        logger.info(f"AI_OPERATIONS.PY: RAW DATA CONVERTED TO DATAFRAME for {recording_name_without_ext}")

        start_time_list = add_times_to_start(start_time, raw_df["order_placed_time"])
        parsed_datetimes= pd.to_datetime(start_time_list)
        raw_df["order_placed_time"]=parsed_datetimes

        return raw_df, recording_name_without_ext, total_token_data
    except Exception as e:
        logger.error(f"Error in transcribe_audio_file for {recording_name_without_ext}: {e}", exc_info=True)
        return None, None

#==================================================================================================================
# Worker function for parallel execution
def process_single_audio_file(audio_file, df_batch_details, df_recording_details, df_product_details, limiter,llm_model_name, llm_model_api_key,client_llm_config_id):
    """Encapsulated logic to process one audio file, passing the limiter down."""
    recording_name_without_ext = os.path.splitext(os.path.basename(audio_file))[0]
    try:
        logger.info(f"Worker starting for: {recording_name_without_ext}")
        
        matching_row = df_recording_details[df_recording_details['recording_name'] == recording_name_without_ext]
        if matching_row.empty:
            logger.warning(f"No DB record found for {recording_name_without_ext}. Skipping.")
            return f"Skipped: No DB record"
        
        # Extract recording and batch ids (matching_row is guaranteed non-empty here)
        if not matching_row.empty:
            recording_id = int(matching_row.iloc[0]['recording_id'])
            # batch_id = matching_row.iloc[0]['batch_id'] if not pd.isna(matching_row.iloc[0]['batch_id']) else new_batch_id
            logger.info(f"Recording ID for {recording_name_without_ext}: {recording_id}")

        if matching_row.iloc[0]['recording_processed_flag']:
            logger.info(f"Skipping already processed file: {recording_name_without_ext}")
            return f"Skipped: Already processed"

        start_time = matching_row.iloc[0]['start_time']
        
        # Transcribe and get data in parallel (this part is already correct)
        recording_id = int(matching_row.iloc[0]['recording_id'])
        
        
        raw_df, _ ,token_data= transcribe_audio_file(
            audio_file=audio_file,
            start_time=start_time,
            recording_name_without_ext=recording_name_without_ext,
            product_name_list=df_product_details['product_name'],
            limiter=limiter ,
            llm_model_name=llm_model_name, 
            llm_model_api_key=llm_model_api_key,
            client_llm_config_id=client_llm_config_id,
            recording_id=recording_id
        )

        # print(f"RAW DF for {recording_name_without_ext}:\n{raw_df.head()}:\n{raw_df.columns}")
        
        if raw_df is None or raw_df.empty:
            raise ValueError("Transcription or AI processing returned no data.")

        max_batch_id = df_batch_details['batch_id'].max()

        # Insert data into the database
        insert_query, list_all_data = prepare_arguments_for_inserting_data_into_table(raw_df, table_name='call_order_details', query='')
        
        insert_data_into_table(insert_query, list_all_data, table_name='call_order_details', args_value='true')
        
        insert_data_into_aps_and_mbo(
            recording_name=str(raw_df["recording_name"].iloc[0]),
            agent_performance_score=int(raw_df["agent_performance_score"].iloc[0]),
            csat_score=int(raw_df["csat_score"].iloc[0]),
            
            miss_buss_opp_summary=str(raw_df["miss_buss_opp_summary"].iloc[0]),
            miss_buss_opp_category=str(raw_df["miss_buss_opp_category"].iloc[0]),
            miss_buss_opp_status=str(raw_df['miss_buss_opp_status'].iloc[0]),
            
            positive_word_by_agent=str(raw_df["positive_word_by_agent"].iloc[0]),
            negative_word_by_agent=str(raw_df["negative_word_by_agent"].iloc[0]),
            positive_word_by_client=str(raw_df["positive_word_by_client"].iloc[0]),
            negative_word_by_client=str(raw_df["negative_word_by_client"].iloc[0]),
            
            call_transcribe=str(raw_df['call_transcribe'].iloc[0]),
            call_translation=str(raw_df['call_translation'].iloc[0]),
            call_summary=str(raw_df['call_summary'].iloc[0]),
            call_action_item=str(raw_df['call_action_item'].iloc[0]),
            product_name=str(raw_df['product_name'].iloc[0]),
            recording_details_data=df_recording_details
        )
        
        prepare_query_for_recording_token_usage(table_name='recording_audit', data=token_data)

        return audio_file, max_batch_id  # Return the file path and max_batch_id to the main process
    except Exception as e:
        logger.error(f"FAILURE processing {recording_name_without_ext}: {e}", exc_info=True)
        return None


# ==================================================================================================================
# Main function orchestrating the parallel processing
def process_recording_data(recording_file_path, audio_files):

    
    # secret_key = get_or_create_secret_key()
    # cipher = Fernet(os.getenv('SECRET_KEY').encode())
    # api_key = os.getenv("GEMINI_API_KEY")
    # encrypted_api_key = cipher.encrypt(api_key.encode())
    
    # prepare_query_for_client_llm_config(table_name='client_llm_config', data=encrypted_api_key.decode())
        

    timestamp = time.strftime("%Y-%m-%d %H:%M:%S")
    logger.info("=" * 80 + f"\nSTARTING PARALLEL PROCESSING of {len(audio_files)} files at {timestamp}\n" + "=" * 80)
    
    prepare_query_for_recording_batch(
                            table_name='recording_batch',
                            data=[(timestamp,)]
                        )
    
    if not audio_files:
        logger.warning("No audio files provided to process.")
        return [], []

    try:
        validate_audio_files(audio_files)

        # --- STEP 1: Fetch shared data ONCE ---
        recording_details_data, product_details_data, client_llm_config_data, batch_select_data = get_data_from_table(
        'false', 'false', 'false', 'false', 
        recording_details_select_query, 
        product_details_select_query , 
        client_llm_config_select_query,
        batch_select_query
        )

        client_llm_config_id = client_llm_config_data[0][0]
        llm_model_name = client_llm_config_data[0][2]
        llm_model_api_key = client_llm_config_data[0][4]

        # print(f"LLM MODEL NAME: {llm_model_name}", f"LLM MODEL API KEY: {llm_model_api_key}")
        
        df_recording_details = pd.DataFrame(recording_details_data, columns=["recording_id", "batch_id" ,"client_key", "rm_id", "recording_name", "recording_processed_flag", "call_type" , "start_time", "end_time"])
        df_batch_details = pd.DataFrame(batch_select_data, columns=["batch_id", "created_date"])
        df_product_details = pd.DataFrame(product_details_data, columns=["product_details_id", "product_name"])
        
        print(f"BATCH DETAILS DF:\n{df_batch_details}")
        
        # --- STEP 2: Initialize Limiter and set Concurrency ---
        limiter = APIRateLimiter(max_calls=2000, period_seconds=60)
        max_workers = client_llm_config_data[0][3]
        logger.info(f"ThreadPoolExecutor will be initialized with up to {max_workers} workers.")
        
        # --- STEP 3: Process files in parallel and collect results ---
        successfully_processed_files = []
        audio_batch_mapping = {}  # {audio_file_name: batch_id}

        with concurrent.futures.ThreadPoolExecutor(max_workers=max_workers) as executor:
            future_to_file = {
                executor.submit(
                    process_single_audio_file,
                    audio,
                    df_batch_details,
                    df_recording_details,
                    df_product_details,
                    limiter,
                    llm_model_name,
                    llm_model_api_key,
                    client_llm_config_id
                ): audio
                for audio in audio_files
            }

            for future in concurrent.futures.as_completed(future_to_file):
                try:
                    result = future.result()

                    if result:
                        # assuming result = (audio_file, batch_id)
                        audio_file, batch_id = result
                        successfully_processed_files.append(audio_file)
                        audio_batch_mapping[audio_file] = batch_id

                        logger.info(f"COMPLETED PARALLEL TASK -> {os.path.basename(audio_file)} | Batch ID: {batch_id}")
                    else:
                        logger.warning("A parallel task returned None. Check logs for details.")

                except Exception as e:
                    logger.error(f"Error in parallel task: {e}", exc_info=True)

        # Optionally log or use the dictionary later
        logger.info(f"Audio-Batch Mapping: {audio_batch_mapping}")
        
        # print(f"Successfully processed files: {successfully_processed_files}\n")
        # print(f"Audio-Batch Mapping: {audio_batch_mapping}")


        logger.info("-" * 30 + "All parallel transcription and insertion tasks have finished.\n" + "-" * 30)
        
        # --- STEP 4: Run final aggregate function ---
        logger.info("Running final aggregation step 'get_match_and_mismatch_df'...")
        
        get_match_and_mismatch_df() 
        
        logger.info("Aggregation complete.")
        
        

        # --- STEP 5: Run sequential, post-processing steps ---
        logger.info("Starting sequential post-processing tasks...")
        backend_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
        # destination_dir = os.path.join(backend_dir, "complete")

        for audio_file, batch_id in audio_batch_mapping.items():
            recording_name_without_ext = os.path.splitext(os.path.basename(audio_file))[0]

            # Pass both recording name and batch_id
            mark_recording_flag(recording_name_without_ext, batch_id)
            logger.info(f"Successfully marked {recording_name_without_ext} (Batch ID: {batch_id}) as processed.")

            # Move the file sequentially
            # move_file_to_complete_folder(audio_file, destination_dir)
            logger.info(f"Successfully moved {recording_name_without_ext} to complete folder.")

        logger.info("-" * 80 + "\nAll sequential tasks have finished.\n" + "-" * 80)

        

    except Exception as e:
        logger.critical(f"A fatal error occurred in the main process: {e}", exc_info=True)
        import traceback
        traceback.print_exc()

    logger.info("=" * 80 + "\nALL PROCESSING FINISHED.\n" + "=" * 80)
    return [], []