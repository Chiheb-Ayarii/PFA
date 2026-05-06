import urllib.request
import json
url = "https://generativelanguage.googleapis.com/v1beta/models?key=AIzaSyDYXqwWZIMczU4fcru3V3wR3-OIFCP6cpI"
req = urllib.request.Request(url)
try:
    response = urllib.request.urlopen(req)
    data = json.loads(response.read())
    print([m['name'] for m in data['models']])
except Exception as e:
    print(e)
