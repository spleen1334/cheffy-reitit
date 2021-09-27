(ns cheffy.middleware
  (:require [ring.middleware.jwt :as jwt]))

(def wrap-auth0
  {:name ::auth0
   :description "Middleware for auth0 authentication and authorization"
   :warp (fn [handler]
           (jwt/wrap-jwt handler
                         {:alg :RS256
                          :jwk-endpoint "https://learn-reitit-clojure-be.eu.auth0.com/.well-known/jwks.json"}))})
