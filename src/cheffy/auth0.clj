(ns cheffy.auth0
  (:require [clj-http.client :as http]
            [muuntaja.core :as m]))

(defn get-test-token
  []
  (->> {:content-type :json
        :cookie-policy :standard
        :body (m/encode "application/json"
                        {:client_id "nv1JHnT6DC4ioLqwIGq8FLPTW4piZaLH"
                         :audience "https://learn-reitit-clojure-be.eu.auth0.com/api/v2/"
                         :grant_type "password"
                         :username "testing@cheffy.app"
                         :password "Test1234"
                         :scope "openid profile email"})}
       (http/post "https://learn-reitit-clojure-be.eu.auth0.com/oauth/token")
       (m/decode-response-body)
       :access_token))

(comment

  (get-test-token)

  )

