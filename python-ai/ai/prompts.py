from typing import List, Union
from pydantic import BaseModel, Field, field_validator
from typing_extensions import Literal
from datetime import datetime
 
 
transcribe_prompt ="""
                    You are tasked with transcription based on audio input. I will provide you with audio files in Hindi, Gujarati, Marathi, Bengali, and Kannada. Your goal is to:
                        1. Listen to the entire audio carefully.
                        2. Generate a detailed transcription of the content.
                        3. Ensure to include:
                            - Timestamps for each speaker in the format [HH:MM:SS].
                            - The name or identifier for each person speaking, where applicable.
                            - Clear differentiation between speakers to avoid confusion.
                    Format the transcription clearly in the following structure:
                    ```
                    [HH:MM:SS] Speaker 1: [Transcription of the speech]
                    [HH:MM:SS] Speaker 2: [Transcription of the speech]
                    [HH:MM:SS] Speaker 1: [Transcription of the speech]
                    ```
                    Make sure that the transcription accurately reflects the spoken words, including any pauses, laughter, or significant non-verbal cues that are relevant.
                    Focus on clarity and detail to ensure an accurate representation of the audio content.
                    If you encounter any words or phrases that are unclear, indicate them with [unclear] in the transcription.
                    If the audio is in a language other than Hindi, Gujarati, Marathi, Bengali, or Kannada, please indicate that the transcription cannot be performed due to language limitations.
                    """


class StockTransaction(BaseModel):
    extracted_instrument_name: str = Field(description="Listen to the conversation carefully and extract the stock name traded in the conversation with details. If no stock name found then write 'N/A'. Translate the stock name in English.")
    price: float = Field(description="Price of the stock traded in the conversation, if no price then write 0. Make sure it should be equal to the stock name. If no price then write 0.")
    quantity: int = Field(description="Quantity of the stock traded in the conversation, if no quantity then write 0. Make sure it should be equal to the stock name. if no quantity then write 0.")
    initiated_by: Literal["RM", "Customer", "N/A"] = Field(description="Who initiated the deal?")
    product_name: str = Field(description="Category of the product from the product list., if no product name then write 'N/A'.")
    transaction_type: Literal["Buy", "Sell", "Enquiry", "N/A"] = Field(description="Type of transaction: Buy, Sell, Enquiry, or 'N/A'.")
    order_status: Literal["Executed", "Pending", "Not Executed", "N/A"] = Field(description="Order Status of the stock traded.")
    enquiry_type: str = Field(description="Specify 'enquiry' or 'recommendation'. If no enquiry type then write 'N/A'.")
    order_placed_time: str = Field(description="Provide order time in MM:SS format. If not found, use start time. If no order time then write '00:00'.")



class ConversationData(BaseModel):
    """Represents all stock transactions found in a conversation."""
    transactions: List[StockTransaction] = Field(description="A list of stock buying and selling transactions. If no transaction then write 'N/A'.")
    miss_buss_opp_status: Literal["y", "n"] = Field(description="Did agent fail to solve the query of the customer? Or customer ask other than stock related query and agent is not able to answer?")
    miss_buss_opp_summary: str = Field(description="Read the Conversation deeply and find any missed business opportunity has done by agent or Agent failed to solve the query of the customer. Write a short descreption of 20 words.")
    miss_buss_opp_category: Literal["Upsell", "Cross-sell", "Retention", "New Product Introduction", "N/A"] = Field(description="""Find out this missed business opportunity fall under which broad of categories. 
                                                                                                                                Category:
                                                                                                                                -   Upsell and Cross-sell are sales and marketing tactics focused on increasing revenue from existing customers by increasing the Average Order Value (AOV) or Customer Lifetime Value (CLV)
                                                                                                                                -   Retention is a core component of Customer Relationship Management and focuses on keeping existing customers.
                                                                                                                                -   New Product Introduction (or New Product Launch) is a key part of Product Marketing and Growth Strategy aimed at acquiring new customers or expanding product offerings to existing ones.
                                                                                                                                -   If no missed business opportunity then write 'N/A'.""
                                                                                                                                """)
    
    csat_score: int = Field(description="Analyze the following customer service transcript and rate the customer satisfaction on a scale of 1 to 100, where 1 means very dissatisfied and 100 means very satisfied. Consider tone, issue resolution, response time, empathy, and clarity. Only return a single number representing the Customer Satisfaction Score (CSAT), calculated based on how satisfied the customer appears. Do not explain your reasoning.")
    agent_performance_score: int = Field(description=""" You are an expert call quality analyst. Evaluate the agent's performance from the following call transcript. Use the format given. 
                                                    - 	Did the agent greet the customer and introduce themselves?
                                                    - 	Did the agent show empathy towards the customer?
                                                    -	Did the agent demonstrate product knowledge?
                                                    -	Was a resolution provided to the customer?
                                                    -	Was the agent polite and did they use an appropriate tone?
                                                    - 	How well did the agent handle dead air?
                                                    -	Did the agent comply with all relevant guidelines?
                                                    -	Was the call handled efficiently?
                                                    -	Overall score between 0 and 100.
                                                    -	Final summary of the evaluation.""")
    call_action_item: str = Field(description="Write a Action item for the agent to do next. That can improve the perfomance of the agent and help agent to perform better.")
    positive_word_by_agent: str = Field(description="List of all translated(English) Positive words used by the agent in the conversation.")
    negative_word_by_agent: str = Field(description="List of all translated Negative(English) words used by the agent in the conversation.")
    positive_word_by_client: str = Field(description="List of all translated(English) Positive words used by the customer in the conversation.")
    negative_word_by_client: str = Field(description="List of all translated Negative(English) words used by the customer in the conversation.")
    
    stop_loss: int = Field(description="It will be 0 everytime")
    target_price: int = Field(description="It will be 0 everytime")
    
    call_translation: str = Field(description=f"Provide the English translation of the conversation. Transcription of the conversation goes here Output: English translation.")
    call_summary: str = Field(description=f"""You are a summarization assistant proficient in condensing conversations. Your task is to generate a brief summary of the discussion held between an Agent and a Customer. Focus on the following key elements.
                                        1. The stock name discussed.
                                        2. The quantity of stocks mentioned.
                                        3. Any additional stocks suggested by the Agent.
                                        4. Any inquiries made by the Customer about stocks.
                                        The summary should be concise and informative, with a word count between 80 to 100 words. Ensure clarity and retention of the essential details in your response.
                                        """)
    # # 🛠️ Fix: handle the "transactions": ["N/A"] case
    # @field_validator("transactions", mode="before")
    # def handle_na_transactions(cls, v):
    #     if isinstance(v, list) and len(v) == 1 and v[0] == "N/A":
    #         # Build a dummy StockTransaction with N/A/0 defaults
    #         return [StockTransaction(
    #             Instrument_Name="N/A",
    #             Price=0,
    #             Quantity=0,
    #             Initiated_by="N/A",
    #             Product_name="N/A",
    #             Transaction_Type="N/A",
    #             Order_Status="N/A",
    #             Enquiry_type="N/A",
    #             Order_placed_time="00:00"
    #         )]
    #     return v
