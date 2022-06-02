# Commands

## H2

## Build

First you need to build the H2 base image. Then run

`docker build -f h2/h2.dockerfile --no-cache -t ev/h2:<docker-image-version> .`

## Run

`docker run --name h2 -p 8082:8082 -p 9092:9093 ev/h2:<docker-image-version>`

https://www.h2database.com/html/cheatSheet.html

## Not supported

_Sequence_ NOORDER -> Specify NOORDER if you do not want to guarantee sequence numbers are generated in order of request. **This is the default**.

_ALTER table ... ENABLE_ **ENABLE** is redundant TBC 
