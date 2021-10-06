(ns cheffy.recipes-tests
  (:require [clojure.test :refer :all]
            [cheffy.server :refer :all]
            [cheffy.test-system :as ts]))

;; FIXTURES
;; Simulates entire flow
(defn recipe-fixture
  [f]
  (ts/go) ; needed for lein test
  ;; 1. Create user auth0
  (ts/create-auth0-test-user
   {:connection "Username-Password-Authentication"
    :email "account-tester@cheffy.app"
    :password "Tester1234"})
  ;; 2. Get token
  (reset! ts/token (ts/get-test-token "account-tester@cheffy.app"))
  ;; 3. Create user
  (ts/test-endpoint :post "/v1/account" {:auth true})
  ;; 4. Update role to cook
  (ts/test-endpoint :put "/v1/account" {:auth true})
  (reset! ts/token (ts/get-test-token "account-tester@cheffy.app"))
  (f)
  ;; 5. Delete user
  (ts/test-endpoint :delete "/v1/account" {:auth true})
  (reset! ts/token nil))

(use-fixtures :once recipe-fixture)

;; VARS
(def recipe-id (atom nil))

(def step-id (atom nil))

(def ingredient-id (atom nil))

;; TEST DATA
(def recipe
  {:img       "https://www.boxfordlibrary.org/wordpress/wp-content/uploads/2014/09/cookbook.png"
   :prep-time 30
   :name      "My Test Recipe"})

(def update-recipe
  (assoc recipe :public false))

(deftest recipes-tests
  (testing "List recipes"
    (testing "with auth -- public and drafts"
      (let [{:keys [status body]} (ts/test-endpoint :get "/v1/recipes" {:auth true})]
        (is (= 200 status))
        (is (vector? (:public body)))
        (is (vector? (:drafts body)))))

    (testing "without auth -- pubic"
      (let [{:keys [status body]} (ts/test-endpoint :get "/v1/recipes" {:auth false})]
        (is (= 200 status))
        (is (vector? (:public body)))
        (is (nil? (:drafts body)))))))

(deftest recipe-tests
  (testing "Create recipe"
    (let [{:keys [status body]} (ts/test-endpoint :post "/v1/recipes" {:auth true :body recipe})]
      (reset! recipe-id (:recipe-id body))
      (is (= status 201))))

  (testing "Update recipe"
    (let [{:keys [status]} (ts/test-endpoint :put (str "/v1/recipes/" @recipe-id) {:auth true :body update-recipe})]
      (is (= status 204))))

  (testing "Favorite recipe"
    (let [{:keys [status]} (ts/test-endpoint :post (str "/v1/recipes/" @recipe-id "/favorite") {:auth true})]
      (is (= status 204))))

  (testing "Unfavorite recipe"
    (let [{:keys [status]} (ts/test-endpoint :delete (str "/v1/recipes/" @recipe-id "/favorite") {:auth true})]
      (is (= status 204))))

  (testing "Create step"
    (let [{:keys [status body]} (ts/test-endpoint :post (str "/v1/recipes/" @recipe-id "/steps")
                                                  {:auth true :body {:description "Step Test Description"
                                                                     :sort 1}})]
      (reset! step-id (:step-id body))
      (is (= status 201))))

  (testing "Update step"
    (let [{:keys [status]} (ts/test-endpoint :put (str "/v1/recipes/" @recipe-id "/steps")
                                             {:auth true :body {:step-id @step-id
                                                                :sort 2
                                                                :description "Updated step"}})]
      (is (= status 204))))

  (testing "Delete step"
    (let [{:keys [status]} (ts/test-endpoint :delete (str "/v1/recipes/" @recipe-id "/steps")
                                             {:auth true :body {:step-id @step-id}})]
      (is (= status 204))))

  (testing "Create ingredient"
    (let [{:keys [status body]} (ts/test-endpoint :post (str "/v1/recipes/" @recipe-id "/ingredients")
                                                  {:auth true :body {:name "Test Ingredient Name"
                                                                     :sort 1
                                                                     :amount 50
                                                                     :measure "g"}})]
      (reset! ingredient-id (:ingredient-id body))
      (is (= status 201))))

  (testing "Update ingredient"
    (let [{:keys [status]} (ts/test-endpoint :put (str "/v1/recipes/" @recipe-id "/ingredients")
                                             {:auth true :body {:ingredient-id @ingredient-id
                                                                :sort 3
                                                                :name "Updated Test name"
                                                                :amount 61
                                                                :measure "kg"}})]
      (is (= status 204))))

  (testing "Delete ingredient"
    (let [{:keys [status]} (ts/test-endpoint :delete (str "/v1/recipes/" @recipe-id "/ingredients")
                                             {:auth true :body {:ingredient-id @ingredient-id}})]
      (is (= status 204))))

  (testing "Delete recipe"
    (let [{:keys [status]} (ts/test-endpoint :delete (str "/v1/recipes/" @recipe-id) {:auth true})]
      (is (= status 204)))))

(comment

  (ts/test-endpoint :post "/v1/recipes" {:auth true :body recipe})

  (ts/test-endpoint :put "/v1/recipes/test-123-123" {:auth true
                                                     :body update-recipe})

  (ts/test-endpoint :put "/v1/recipes/test-123-123/favorite" {:auth true})

  (ts/test-endpoint :put "/v1/recipes/test-123-123/unfavorite" {:auth true})

  (ts/test-endpoint :delete "/v1/recipes/test-123-123" {:auth true}))

