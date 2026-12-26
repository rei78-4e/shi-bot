(ns register)

(def env (.-env js/process))

(def res
  (js-await
   (js/fetch (str "https://discord.com/api/v10/applications/"
                  (.-DISCORD_APP_ID env) "/commands")
             {:method "PUT"
              :headers {"Content-type" "application/json"
                        "Authorization" (str "Bot " (.-DISCORD_TOKEN env))}
              :body (js/JSON.stringify [{:name "ping" :description "resp pong!"}
                                        {:name "shi"  :description "突然の死!"
                                         :options [{:name "src-str" :description "突然死ぬ文字列" :type 3}]}])})))

(println (.-status res) (js-await (.text res)))

(when-not (.-ok res) (js/process.exit 1))
