from datetime import datetime, timedelta
from dotenv import load_dotenv
from cryptography.fernet import Fernet
from config.path_config import ENV_FILE
from typing import List
import numpy as np
import logging
import pandas as pd
import os
import shutil
import ast
import re

logger = logging.getLogger(__name__)

def add_times_to_start(start_time, time_list):
    """
    Add a list of times to a start time to get a list of datetime objects.
    Handles MM:SS and HH:MM:SS formats, skips invalid entries.

    Args:
        start_time (datetime): The starting time to which the durations will be added.
        time_list (list[str]): List of times in "MM:SS" or "HH:MM:SS" format.

    Returns:
        list[str]: List of datetime strings in "YYYY-MM-DD HH:MM:SS" format after adding the times.
    """
    new_times = []
    try:
        for mmss in time_list:
            # Ensure it's a string for splitting
            if not isinstance(mmss, str):
                mmss = str(mmss)

            parts = mmss.strip().split(":")
            if len(parts) == 2:  # MM:SS
                minutes, seconds = map(int, parts)
            elif len(parts) == 3:  # HH:MM:SS
                hours, minutes, seconds = map(int, parts)
                minutes += hours * 60
            else:
                logger.warning(f"Skipping invalid time format: {mmss}")
                continue

            delta = timedelta(minutes=minutes, seconds=seconds)
            new_time = start_time + delta
            new_times.append(new_time.strftime("%Y-%m-%d %H:%M:%S"))

        return new_times

    except Exception as e:
        logger.info(f"UTILS.PY: Error adding times to start: {e}")
        return []



def convert_numpy_types(value):
    """Converts numpy data types to native Python types."""
    if isinstance(value, (np.generic,)):  # covers np.int64, np.float64, etc.
        return value.item()
    elif isinstance(value, (list, tuple)):
        return tuple(convert_numpy_types(v) for v in value)
    elif isinstance(value, dict):
        return {k: convert_numpy_types(v) for k, v in value.items()}
    return value

def move_file_to_complete_folder(audio_file, destination_dir):
    """Move audio file to complete folder

    Args:
        audio_file (_type_): _description_
        destination_dir (_type_): _description_
    """
    try:
        logger.info(f"Started Moving {audio_file} to {destination_dir}")
        # Move audio file to complete folder
        backend_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
        destination_dir = os.path.join(backend_dir, "complete")
        # Make sure destination exists
        os.makedirs(destination_dir, exist_ok=True)
        shutil.move(audio_file, os.path.join(destination_dir, os.path.basename(audio_file)))
        
        logger.info(f"Moved {audio_file} to {destination_dir}")

    except Exception as e:
        logger.info(f"UTILS.PY: Error moving file to complete folder: {e}")


def convert_llm_response_to_dataframe(response, transcription: str, recording_name: str) -> pd.DataFrame:

    try:
        # Step 1: Convert to string if needed
        if not isinstance(response, str):
            response = str(response)

        # Step 2: Extract the transactions block
        transactions_match = re.search(r'transactions=\[(.*?)\]\s', response, re.DOTALL)
        transactions_data = []

        if transactions_match:
            transactions_raw = '[' + transactions_match.group(1).strip() + ']'

            # Clean it: replace StockTransaction( with { and ) with }
            transactions_clean = re.sub(r'StockTransaction\(', '{', transactions_raw)
            transactions_clean = transactions_clean.replace(')', '}')

            # Replace all = with : inside that cleaned string
            # But be careful: don’t break values like 'Agent did not cross-sell'
            # So do this carefully using regex
            transactions_clean = re.sub(r'(\w+)=', r'"\1":', transactions_clean)

            # Now it's a valid list of dictionaries
            transactions_data = ast.literal_eval(transactions_clean)

        # Step 3: Extract metadata (everything after the transactions list)
        metadata_str = response.split('] ', 1)[-1].strip()
        metadata_pattern = r'(\w+)=(".*?"|\'.*?\'|[^ ]+)'
        metadata_matches = re.findall(metadata_pattern, metadata_str)

        metadata_dict = {}
        for key, value in metadata_matches: 
            if isinstance(value, str) and (value.startswith('"') or value.startswith("'")):
                value = value[1:-1]
            metadata_dict[key] = value

        # Add the two provided fields
        metadata_dict["call_transcribe"] = transcription
        metadata_dict["recording_name"] = recording_name
        
        # Step 4: Attach metadata to each transaction
        for txn in transactions_data:
            txn.update(metadata_dict)

        # Step 5: Convert to DataFrame
        df = pd.DataFrame(transactions_data)
        return df

    except Exception as e:
        logger.info(f"Error parsing transactions data: {e}")
        raise

def get_or_create_secret_key():
    # make sure .env exists
    if not os.path.exists(ENV_FILE):
        open(ENV_FILE, "w").close()
    
    # read .env content
    with open(ENV_FILE, "r") as f:
        lines = f.readlines()
    
    secret_key = None
    updated_lines = []
    
    for line in lines:
        if line.startswith("SECRET_KEY"):
            # extract existing key
            key_val = line.strip().split("=", 1)[1].strip()
            key_val = key_val.strip('"')  # remove quotes if any
            secret_key = key_val
            # keep it with quotes
            updated_lines.append(f'SECRET_KEY="{secret_key}"\n')
        else:
            updated_lines.append(line)
    
    # if no SECRET_KEY found, generate one
    if not secret_key:
        secret_key = Fernet.generate_key().decode()
        updated_lines.append(f'\nSECRET_KEY="{secret_key}"\n')
        print(f"✅ SECRET_KEY generated and saved to the .ENV file Successfully")

    # write back the file (ensures quotes are always there)
    with open(ENV_FILE, "w") as f:
        f.writelines(updated_lines)
    
    # reload .env into environment
    load_dotenv(override=True)
    return secret_key