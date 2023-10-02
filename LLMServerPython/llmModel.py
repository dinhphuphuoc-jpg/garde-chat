import os
import sys
import sqlite3

import openai
from langchain.chains import ConversationalRetrievalChain, RetrievalQA
from langchain.chat_models import ChatOpenAI
from langchain.document_loaders import DirectoryLoader, TextLoader
from langchain.embeddings import OpenAIEmbeddings
from langchain.indexes import VectorstoreIndexCreator
from langchain.indexes.vectorstore import VectorStoreIndexWrapper
from langchain.llms import OpenAI
from langchain.vectorstores import Chroma
from pathlib import Path



class LlmModel:
  'This class manages the models utilized by the bot. It allows to create and upate models that are used'
  loader = DirectoryLoader("data/")
  # index = VectorstoreIndexCreator().from_loaders([loader])

  def __init__(self):
    'empty constructor for now. till I decide we need to do something about it.'
  def persistDataModel(self, dataId, dataInput, chatgptApiKey):
    #create a text file for the input
    self.createTextFile(dataId, dataInput)  
    # create the vector database for the input. 
    self.createVectorStoreDatabase(dataId=dataId, chatgptApiKey=chatgptApiKey)
  
  def retrieveVectorStoreDatabase(cls, dataId, chatgptApiKey):
    print("Reusing index...\n")
    vectorstore = Chroma(persist_directory="vectorDb/" + dataId, embedding_function=OpenAIEmbeddings(openai_api_key=chatgptApiKey))
    index = VectorStoreIndexWrapper(vectorstore=vectorstore)
    return index

    
  def createTextFile(self, dataId, dataInput):
    # create a directory if needed.
    dataPath = "data/" + dataId
    if not os.path.exists(dataPath):
      Path(dataPath).mkdir(parents=True, exist_ok=True)
    # create file if needed
    #open text file
    text_file = open(dataPath + "/" + "data.txt", "w") 
    #write string to file
    n = text_file.write(dataInput)
    text_file.close()


  def createVectorStoreDatabase(self, dataId, chatgptApiKey):
    # create a vectorDb directory if needed.
    vectorBaseDirectory = "vectorDb"
    if not os.path.exists(vectorBaseDirectory):
      Path(vectorBaseDirectory).mkdir(parents=True, exist_ok=True)
    databaseDirectory = vectorBaseDirectory + "/" + dataId
    loader = DirectoryLoader("data/" + dataId)
    
    index = VectorstoreIndexCreator(embedding=OpenAIEmbeddings(openai_api_key=chatgptApiKey), vectorstore_kwargs={"persist_directory":databaseDirectory}).from_loaders([loader])

