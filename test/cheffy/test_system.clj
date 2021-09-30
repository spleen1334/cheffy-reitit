(ns cheffy.test-system
  (:require  [clojure.test :refer :all]
             [integrant.core :as ig]
             [integrant.repl :as ig-repl]
             [integrant.repl.state :as state]
             [ring.mock.request :as mock]
             [muuntaja.core :as m]
             [cheffy.auth0 :as auth0]))

(ig-repl/set-prep!
 (fn [] (-> "resources/config.edn" slurp ig/read-string)))

(def go ig-repl/go)

(def token (atom nil))

(defn token-fixture
  [f]
  (go) ; needed for lein test
  (reset! token (auth0/get-test-token))
  (f)
  (reset! token nil))

;; Integration tests
(defn test-endpoint
  ([method uri]
   (test-endpoint method uri nil))
  ([method uri opts]
   (let [app (-> state/system :cheffy/app)
         request (app (-> (mock/request method uri)
                          (cond-> (:auth opts) (mock/header :authorization (str "Bearer " (or @token (auth0/get-test-token))))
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

  )
