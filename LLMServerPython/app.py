
from llmTalk import LlmTalk
from llmModel import LlmModel

import constants


# using flask_restful
from flask import Flask, jsonify, request
from flask_restful import Resource, Api

# creating the flask app
app = Flask(__name__)
# creating an API object
api = Api(app)



# making a class for a particular resource
# the get, post methods correspond to get and post requests
# they are automatically mapped by flask_restful.
# other methods include put, delete, etc.
class Hello(Resource):

    # corresponds to the GET request.
    # this function is called whenever there
    # is a GET request for this resource
    def get(self):

        return jsonify({'message': 'hello world'})

    # Corresponds to POST request
    def post(self):
        
        data = request.get_json()     # status code
        return jsonify({'data': data}), 201


# another resource to calculate the square of a number
class Square(Resource):
    def get(self, num):
        return jsonify({'square': num**2})

# another resource to calculate the square of a number
class CompletionRequest(Resource):
    # @app.route('/get_data/<string_param>', methods=['GET'])
    def get(self, string_param):
        llmTalk = LlmTalk()
        completionAnswer = llmTalk.whatever(string_param)
        return jsonify({'completionAnswer': completionAnswer})
    def post(self):
        data = request.get_json()  # Get the JSON data from the request body

        if "completionRequest" in data and "databaseName" in data and "chatgptApiKey" in data and "restrictToLocalKnowledge" in data:
            completionRequest = data["completionRequest"]
            databaseName = data["databaseName"]
            chatgptApiKey = data["chatgptApiKey"]
            restrictToLocalKnowledge = data["restrictToLocalKnowledge"]
            # print ("Completion request coming up====>>>")
            # print ( len( gptCompletionRequest['arrayproperty1'] ))
            # print (data)
            # You can now use 'name' and 'address' as needed
            llmTalk = LlmTalk()
            completionAnswer = llmTalk.chatCall(completionRequest, databaseName, chatgptApiKey, restrictToLocalKnowledge)
            return jsonify({'completionAnswer': completionAnswer})
            
        else:
            return jsonify({'error': '"completionRequest" and "databaseName" and "chatgptApiKey" and "restrictToLocalKnowledge" fields are required.'})


# another resource to calculate the square of a number
class TrainingData(Resource):
    # @app.route('/get_data/<string_param>', methods=['GET'])
    def get(self):
        return jsonify({'ok': 'ok'})
    def post(self):
        data = request.get_json()  # Get the JSON data from the request body

        if "textData" in data and "dataId" in data and "chatgptApiKey" in data:
            textData = data["textData"]
            dataId = data["dataId"]
            chatgptApiKey = data["chatgptApiKey"]
            # You can now use 'name' and 'address' as needed
            llmModel = LlmModel()
            llmModel.persistDataModel(dataId, textData, chatgptApiKey)
            
            return jsonify({'result': 'ok'})
        else:
            return jsonify({'error': '"textData" and "dataId" and "chatgptApiKey"  fields are required'})


# adding the defined resources along with their corresponding urls
api.add_resource(Hello, '/')
api.add_resource(Square, '/square/<int:num>')
# api.add_resource(CompletionRequest, '/completion/<string_param>')
api.add_resource(CompletionRequest, '/completion')
api.add_resource(TrainingData, '/data')


# driver function
if __name__ == '__main__':

    app.run(debug = True)
