(ns cheffy.recipes-tests
  (:require [clojure.test :refer :all]
            [cheffy.server :refer :all]
            [cheffy.test-system :as ts]))

(use-fixtures :once ts/token-fixture)

(def recipe-id (atom nil))

(def step-id (atom nil))

(def ingredient-id (atom nil))

(def recipe
  {:img       "https://www.boxfordlibrary.org/wordpress/wp-content/uploads/2014/09/cookbook.png"
   :prep-time 30
   :name      "My Test Recipe"})

(def step
  {:description "Step Test Description"
   :sort 1})

(def ingredient
  {:name "Test Ingredient Name"
   :sort 1
   :amount 50
   :measure "g"})

(def update-recipe
  (assoc recipe :public false))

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
                                                  {:auth true :body step})]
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
                                                  {:auth true :body ingredient})]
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
