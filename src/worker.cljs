(ns worker (:require ["discord-interactions" :refer [verifyKey]]
                     ["string-width$default" :as string-width]
                     [clojure.string :as str]))

(defn args [data]
  (into {} (map (fn [o] [(:name o) (:value o)]) (:options data))))

(defn shi [s]
  (letfn [(longest-line-length [s]
            (->> (str/split-lines s)
                 (map #(string-width %))
                 (reduce max)))

          (str-rep [s n]
            (letfn [(helper [s n acc]
                      (cond
                        (zero? n) acc
                        :else (helper s (- n 1) (str acc s))))]
              (helper s n "")))
          (deco [l]
            {:top    (str "＿" (str-rep "人" l) "＿")
             :bottom (str "￣" (str-rep "Y^" l) "￣")})
          (fmt [s]
            (let [w (longest-line-length s)
                  l      (+ w (mod w 2))
                  decoed (deco (+ 2 (/ l 2)))
                  ws (fn [s l] (str-rep " " (- l (string-width s))))]
              (str (:top decoed)
                   "\n"
                   (->> (str/split-lines s)
                        (map #(str "＞　" % (ws % l) "　＜"))
                        (str/join "\n"))
                   "\n"
                   (:bottom decoed))))]
    (fmt s)))

(defn handle [{:keys [type data]}]
  (cond
    (= type 1) {:type 1}
    (= (:name data) "ping") {:type 4 :data {:content "pong"}}
    (= (:name data) "shi")
    (let [{:keys [src-str] :or {src-str "これが突然の死ナリ"}} (args data)]
      {:type 4 :data {:content (shi src-str)}})
    :else {:type 4 :data {:content "unkown command"}}))

(defn ^:async fetch-handler [req env]
  (if (not= (.-method req) "POST")
    (js/Response. "ok")
    (let [sig  (.get (.-headers req) "x-signature-ed25519")
          ts   (.get (.-headers req) "x-signature-timestamp")
          body (js-await (.text req))
          ok   (and sig ts
                    (js-await (verifyKey body sig ts (.-DISCORD_PUBLIC_KEY env))))]
      (if ok
        (js/Response.json (handle (js/JSON.parse body)))
        (js/Response. "bas signature" {:status 401})))))

(def default {:fetch fetch-handler})
