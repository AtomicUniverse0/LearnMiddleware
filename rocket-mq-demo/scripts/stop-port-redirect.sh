#!/bin/zsh

lsof -t -i :9876 -i :10909 -i :10911 -i :10912 -i :8080 -i :8081 -i :18080 | xargs kill
