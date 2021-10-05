(ns cheffy.auth0
  (:require [clj-http.client :as http]
            [muuntaja.core :as m]))

(defn get-test-token
  [email]
  (->> {:content-type :json
        :cookie-policy :standard
        :body (m/encode "application/json"
                        {:client_id "nv1JHnT6DC4ioLqwIGq8FLPTW4piZaLH"
                         :audience "https://learn-reitit-clojure-be.eu.auth0.com/api/v2/"
                         :grant_type "password"
                         :username email
                         :password "Tester1234"
                         :scope "openid profile email"})}
       (http/post "https://learn-reitit-clojure-be.eu.auth0.com/oauth/token")
       (m/decode-response-body)
       :access_token))

(defn get-management-token
  []
  (->> {:throw-exception false
        :content-type :json
        :cookie-policy :standard
        :body (m/encode "application/json"
                        {:client_id "Q88ixHqwOaXLr7HGFhlNSAPH91HK5MDS"
                         :client_secret "CeOFbGYG4LTkV_xIp9iAt9iER_pOliazllE5vdrqhRGVxPT57jc1uiH7WgG0SHEq"
                         :audience "https://learn-reitit-clojure-be.eu.auth0.com/api/v2/"
                         :grant_type "client_credentials"})}
       (http/post "https://learn-reitit-clojure-be.eu.auth0.com/oauth/token")
       (m/decode-response-body)
       :access_token))

(defn get-role-id
  [token]
  (->> {:headers {"Authorization" (str "Bearer " token)}
        :throw-exceptions false
        :content-type :json
        :cookie-policy :standard}
       (http/get "https://learn-reitit-clojure-be.eu.auth0.com/api/v2/roles")
       (m/decode-response-body)
       (filter (fn [role] (= (:name role) "manage-recipes")))
       (first)
       :id))

(defn create-auth0-user
  [{:keys [connection email password]}]
  (->> {:headers {"Authorization" (str "Bearer " (get-management-token))}
        :throw-exceptions false
        :content-type :json
        :cookie-policy :standard
        :body (m/encode "application/json"
                        {:connection connection
                         :email email
                         :password password})}
       (http/post "https://learn-reitit-clojure-be.eu.auth0.com/api/v2/users")
       (m/decode-response-body)))

(comment

  (get-test-token "testerica@cheffy.app")

  (get-management-token)

  (get-role-id get-management-token)

    (let [uid "auth0|6151f3a925f2030068fc3c85"
          token (get-management-token)]
      (->> {:headers          {"Authorization" (str "Bearer " token)}
            :cookie-policy    :standard
            :content-type     :json
            :throw-exceptions false
            #_#_:body             (m/encode "application/json"
                                            {:roles [(get-role-id token)]})}
           (http/get (str "https://learn-reitit-clojure-be.eu.auth0.com/api/v2/users/" uid "/roles"))))


    (create-auth0-user
     {:connection "Username-Password-Authentication"
      :email "account-tester123@cheffy.app"
      :password "Tester1234"})

    )

