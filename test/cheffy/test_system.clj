(ns cheffy.test-system
  (:require  [clojure.test :refer :all]
             [integrant.core :as ig]
             [integrant.repl :as ig-repl]
             [integrant.repl.state :as state]
             [ring.mock.request :as mock]
             [muuntaja.core :as m]
             [cheffy.auth0 :as auth]))

(ig-repl/set-prep!
 (fn [] (-> "resources/config.edn" slurp ig/read-string)))

(def go ig-repl/go)

;; Integration tests
(defn test-endpoint
  ([method uri]
   (test-endpoint method uri nil))
  ([method uri opts]
   (go)
  (let [app (-> state/system :cheffy/app)
        request (app (-> (mock/request method uri)
                 (cond-> (:auth opts) (mock/header :authorization (str "Bearer " (auth/get-test-token)))
                         (:body opts) (mock/json-body (:body opts)))))]
    (update request :body (fn [data] (m/decode "application/json" data))))))

(comment
  ;; (let [request (test-endpoint :get "/v1/recipes")
  ;;       decoded-request (m/decode-response-body request)]
  ;;   (assoc request :body decoded-request))

  (test-endpoint :get "/v1/recipes")

  (test-endpoint :post "/v1/recipes" {:img "string"
                                      :name "Test Name"
                                      :prep-time 33}))
