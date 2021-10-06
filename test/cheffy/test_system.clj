(ns cheffy.test-system
  (:require  [clojure.test :refer :all]
             [integrant.core :as ig]
             [integrant.repl :as ig-repl]
             [integrant.repl.state :as state]
             [ring.mock.request :as mock]
             [cheffy.auth0 :as auth0]
             [clj-http.client :as http]
             [muuntaja.core :as m]))


;; AUTH0 TEST
(defn create-auth0-test-user
  [{:keys [connection email password]}]
  (let [auth0 (-> state/system :auth/auth0)]
    (->> {:headers {"Authorization" (str "Bearer " (auth0/get-management-token auth0))}
          :throw-exceptions false
          :content-type :json
          :cookie-policy :standard
          :body (m/encode "application/json"
                          {:connection connection
                           :email email
                           :password password})}
         (http/post "https://learn-reitit-clojure-be.eu.auth0.com/api/v2/users")
         (m/decode-response-body))))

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


;; LEIN TEST SETUP
(ig-repl/set-prep!
 (fn [] (-> "resources/config.edn" slurp ig/read-string)))
(def go ig-repl/go)


;; VARS
(def token (atom nil))


;; INTEGRATION TESTS
(defn test-endpoint
  ([method uri]
   (test-endpoint method uri nil))
  ([method uri opts]
   (let [app (-> state/system :cheffy/app)
         request (app (-> (mock/request method uri)
                          (cond-> (:auth opts) (mock/header :authorization (str "Bearer " (or @token (get-test-token "testing@cheffy.app"))))
                                  (:body opts) (mock/json-body (:body opts)))))]
     (update request :body (partial m/decode "application/json")))))



(comment
  ;; (let [request (test-endpoint :get "/v1/recipes")
  ;;       decoded-request (m/decode-response-body request)]
  ;;   (assoc request :body decoded-request))

  (test-endpoint :get "/v1/recipes")

  (test-endpoint :post "/v1/recipes" {:img "string"
                                      :name "Test Name"
                                      :prep-time 33})
  (test-endpoint :post "/v1/recipes" {:auth true :body {:img "test.png"
                                                        :name "Test REPL"
                                                        :prep-time 22}})

  (get-test-token "testing@cheffy.app")

  (create-auth0-test-user
   {:connection "Username-Password-Authentication"
    :email "testing@cheffy.app"
    :password "Tester1234"}))

