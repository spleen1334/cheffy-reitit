(ns user
  (:require
   [integrant.repl :as ig-repl]
   [integrant.core :as ig]
   [integrant.repl.state :as state]
   [cheffy.server]
   [next.jdbc :as jdbc]
   [next.jdbc.sql :as sql]
   [reitit.core]
   [reitit.coercion]
   [reitit.coercion.spec]))


(ig-repl/set-prep!
 (fn [] (-> "dev/resources/config.edn" slurp ig/read-string)))

(def go ig-repl/go)
(def halt ig-repl/halt)
(def reset ig-repl/reset)
(def reset-all ig-repl/reset-all)

(def app (-> state/system :cheffy/app))
(def db (-> state/system :db/postgres))

;; Test
(def router
  (reitit.core/router
   ["/v1/recipes/:recipe-id"
    {:coercion reitit.coercion.spec/coercion
     :parameters {:path {:recipe-id int?}}}]
   {:compile reitit.coercion/compile-request-coercers}))

(comment

  (set! *print-namespace-maps* false)

  (let [conversations (sql/find-by-keys db :conversation {:uid "auth0|5ef440986e8fbb001355fd9c"})]
    (for [{:conversation/keys [conversation-id]} conversations]
      :let [created-at (sql/query db ["SELECT created_at FROM message
                                       WHERE conversation_id = ?
                                       ORDER BY created_at DESC
                                       LIMIT 1" "8d4ab926-d5cc-483d-9af0-19627ed468eb"])
            with (sql/query db ["SELECT uid FROM conversation
                                 WHERE uid != ? AND conversation_id = ?" "auth0|5ef440986e8fbb001355fd9c" "8d4ab926-d5cc-483d-9af0-19627ed468eb"])
            [{:account/keys [name picture]}] (sql/find-by-keys db :account {:uid "mark@mailinator.com"})]))

  (go)

  (app {:request-method :get
        :uri "/swagger.json"})

  (sql/update! db :recipe {:name "Testing update name"} {:recipe-id "a3dde84c-4a33-45aa-b0f3-4bf9ac997680"})

  (require '[clojure.pprint :refer [pprint]])
  ;; (require '[reitit.core])
  ;; (require '[reitit.coercion])
  ;; (require '[reitit.coercion.spec])

  (reitit.coercion/coerce!
   (reitit.core/match-by-path router "/v1/recipes/1234"))

  (-> (app {:request-method :get
            :uri "/v1/recipes/1234-recipe"})
      :body
      (slurp))

  (-> (app {:request-method :post
            :uri "/v1/recipes"
            :body-params {:name "Janjetina"
                          :prep-time 40
                          :img "image-url.jpg"}})
      :body
      (slurp))

  (pprint (macroexpand '(ns coercion (:require [clojure.pprint :refer [pprint]]))))

  (jdbc/execute! db ["SELECT * FROM RECIPE WHERE uid = 'auth0|5ef440986e8fbb001355fd9c'"])

  (time
   (with-open [conn (jdbc/get-connection db)]
     {:public (sql/find-by-keys conn :recipe {:public true})
      :drafts (sql/find-by-keys conn :recipe {:public false :uid "auth0|5ef440986e8fbb001355fd9c"})}))

  (with-open [conn (jdbc/get-connection db)]
    (let [recipe-id "a1995316-80ea-4a98-939d-7c6295e4bb46"
          [recipe] (sql/find-by-keys conn :recipe {:recipe_id recipe-id})
          steps (sql/find-by-keys conn :step {:recipe_id recipe-id})
          ingredients (sql/find-by-keys conn :ingredient {:recipe_id recipe-id})]
      (when (seq recipe)
        (assoc recipe
               :recipe/steps steps
               :recipe/ingredients ingredients)))))
