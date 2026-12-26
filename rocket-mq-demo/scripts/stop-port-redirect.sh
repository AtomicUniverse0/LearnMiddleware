#!/bin/zsh

lsof -t -i :9876 -i :10909 -i :10911 -i :10912 -i :8181 -i :8182 | xargs kill
