(ns tasks)

(require '[babashka.fs :as fs])
(require '[babashka.process :refer [shell]])
(require '[clojure.string :as str])


(defn generate-dependency-installation-commands [os]
  (case os
    (= "Darwin") (let [osx-dependencies ["pkg-config"
                                         "automake"
                                         "texinfo"
                                         "jpeg"
                                         "giflib"
                                         "libtiff"
                                         "jansson"
                                         "libpng"
                                         "librsvg"
                                         "gnutls"
                                         "libgccjit"
                                         "tree-sitter"]
                       osx-install-dependencies-command (str/join " "
                                                                  (concat ["brew" "install"]
                                                                          osx-dependencies))]
                   osx-install-dependencies-command)))

(defn generate-build-commands [os]
  (let [os "Darwin"
        osx-dependencies ["pkg-config"
                          "automake"
                          "texinfo"
                          "jpeg"
                          "giflib"
                          "libtiff"
                          "jansson"
                          "libpng"
                          "librsvg"
                          "gnutls"
                          "libgccjit"
                          "tree-sitter"]
        osx-install-dependencies-command  (str/join " "
                                                    (concat ["brew" "install"]
                                                            osx-dependencies))
        git-command (str/join " "
                              ["git"
                               "clone"
                               "--depth"
                               "1"
                               "--branch"
                               "emacs-31"
                               "https://git.savannah.gnu.org/git/emacs.git"])
        autogen-command "./autogen.sh"
        additional-osx-flags ["--with-ns" "--with-xwidgets"]
        build-flags (cond-> ["--disable-acl"
 	                         "--disable-silent-rules"
 	                         "--with-gnutls"
 	                         "--without-x"
 	                         "--with-xml2"
 	                         "--without-dbus"
 	                         "--without-selinux"
 	                         "--without-pop"
 	                         "--without-mailutils"
 	                         "--with-tree-sitter"
 	                         "--with-native-compilation=aot"
 	                         "--without-compress-install"]
                      (= "Darwin" os) (conj additional-osx-flags))
        configure-command (str/join " "
                                    (conj ["./configure"]
                                          build-flags))
        build-command "make -j8 bootstrap"
        commands [osx-install-dependencies-command
                  git-command
                  autogen-command
                  configure-command
                  build-command
                  ]
        ]
    build-flags
    )
  )

(defn build! []
  (let [os! (-> (shell {:out :string} "uname -s")
                :out
                str/trim)
        git-command (str/join " "
                              ["git"
                               "clone"
                               "--depth"
                               "1"
                               "--branch"
                               "emacs-31"
                               "https://git.savannah.gnu.org/git/emacs.git"])
        autogen-command "./autogen.sh"
        additional-osx-flags (if (= "Darwin" os!)
                               ["--with-ns" "--with-xwidgets"]
                               [])
        build-flags (concat ["--disable-acl"
 	                         "--disable-silent-rules"
 	                         "--with-gnutls"
 	                         "--without-x"
 	                         "--with-xml2"
 	                         "--without-dbus"
 	                         "--without-selinux"
 	                         "--without-pop"
 	                         "--without-mailutils"
 	                         "--with-tree-sitter"
 	                         "--with-native-compilation=aot"
 	                         "--without-compress-install"]
                            additional-osx-flags)
        configure-command (str/join " "
                                    (concat ["./configure"]
                                            build-flags))
        build-command "make -j8 bootstrap"
        ]
    (when (= "Darwin" os!)
      (let [packages ["pkg-config"
                      "automake"
                      "texinfo"
                      "jpeg"
                      "giflib"
                      "libtiff"
                      "jansson"
                      "libpng"
                      "librsvg"
                      "gnutls"
                      "libgccjit"
                      "tree-sitter"]
            command (str/join " " (concat ["brew" "install"]
                                          packages))]
        (println "Installing OSX dependencies.")
        (println command)
        )
      )
    (println os!)
    (fs/create-dirs "src")
    (println (str "Executing: " git-command))
    (comment (shell {:dir "src"} git-command))
    (println (str "Executing: " autogen-command))
    (comment (shell {:dir "src/emacs"
                     :extra-env {"CC" "gcc-15"}} autogen-command))
    (println (str "Executing: " configure-command))
    (comment (shell {:dir "src/emacs"
                     :extra-env {"CFLAGS" "-O2 -march=native"}}
                    configure-command))
    (println (str "Executing: " build-command))
    (shell {:dir "src/emacs"} build-command)
    ))


(comment
  
  :rcf)
