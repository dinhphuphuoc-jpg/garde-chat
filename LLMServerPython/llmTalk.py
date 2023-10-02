import os
import sys
import sqlite3

import openai
from langchain.chains import ConversationalRetrievalChain, RetrievalQA
from langchain.chat_models import ChatOpenAI
from langchain.prompts.chat import (
    ChatPromptTemplate,
    SystemMessagePromptTemplate,
    AIMessagePromptTemplate,
    HumanMessagePromptTemplate,
)
from langchain.schema import AIMessage, HumanMessage, SystemMessage
from langchain.document_loaders import DirectoryLoader, TextLoader
from langchain.embeddings import OpenAIEmbeddings
from langchain.indexes import VectorstoreIndexCreator
from langchain.indexes.vectorstore import VectorStoreIndexWrapper
from langchain.llms import OpenAI
from langchain.vectorstores import Chroma

import constants

from llmModel import LlmModel


class LlmTalk:
  'This class defines methods to make a call to an LLM model'
  loader = DirectoryLoader("data/")
#   index = VectorstoreIndexCreator().from_loaders([loader])

  def __init__(self):
    'empty constructor for now. till I decide we need to do something about it.'

  def chatCall(self, completionRequest, databaseName, chatgptApiKey, restrictToLocalKnowledge):
    llmModel = LlmModel()
    index = llmModel.retrieveVectorStoreDatabase(databaseName, chatgptApiKey)
    model = completionRequest['model']
    
    
    chatMessages = completionRequest['messages']
    # find the last user input lastUserInput
    lastUserMessage = ""
    chat_history = []
    for message in chatMessages:
      if message['role'] == "user":
        lastUserMessage = message['content']

    # TODO: WE STILL NEED TO FIGURE OUT A WAY TO CONSIDER THE PROMPT WHEN NOT RESTRICTING THE BOT 
	# TO LOCAL KNOWLEDGE. NEED TO FIGURE OUT SO INJECT THE HISTORY OF THE CONVERSATION ON THIS BOT
	# SO WE KEEP CONTEXT AND THE BOT REMEMBERS ITEMS.  
    
    if restrictToLocalKnowledge is True:
      llmNone = OpenAI(openai_api_key=chatgptApiKey)
      result = index.query(lastUserMessage, llmNone)
      return result
    
    llm = ChatOpenAI(openai_api_key=chatgptApiKey, model=model)
    
    chain = ConversationalRetrievalChain.from_llm(
      llm=llm,
      retriever=index.vectorstore.as_retriever(search_kwargs={"k": 1}),
    )
    chat_history = []
    result = chain({"question": lastUserMessage, "chat_history": chat_history})
    return result['answer']
