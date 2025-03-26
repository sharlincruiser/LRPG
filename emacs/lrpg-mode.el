;;; lrpg mode

(defvar lrpg-keywords nil "lrpg keywords")
(setq lrpg-keywords '("KEYWORDS" "SINGLE" "CLASS" "COMMENT"))

(defvar lrpg-constants nil "lrpg constants")
(setq lrpg-constants '("end"))

(defvar lrpg-fontlock nil "list for font-lock-defaults")

(setq lrpg-fontlock
      (let (xconstants-regex
            xkeywords-regex
            xfunctions-regex
            xstring-regex
            xnonterm-regex)
        (setq xconstants-regex (regexp-opt lrpg-constants 'words))
        (setq xkeywords-regex (regexp-opt lrpg-keywords 'words))
        (setq xfunctions-regex (regexp-quote "~code" "~lex"))
        (setq xstring-regex (rx "`" (0+ (or letter "_" "*" ":" "+" "{" "}" digit)) "`"))
        (setq xnonterm-regex (rx (1+ (or letter "_" "'" digit)) (0+ " ") "::="))
        
        (list (cons xconstants-regex 'font-lock-constant-face)
              (cons xfunctions-regex 'font-lock-function-name-face)
              (cons xkeywords-regex 'font-lock-keyword-face)
              (cons xstring-regex 'font-lock-preprocessor-face)
              (cons xnonterm-regex 'font-lock-variable-name-face))))

;;;###autoload
(define-derived-mode lrpg-mode prog-mode "lrpg mode"
  "Major mode for LRPG Language"
  (setq font-lock-defaults '((lrpg-fontlock))))

(add-to-list 'auto-mode-alist '("\\.bnf\\'" . lrpg-mode))

;; add the mode to the `features' list
(provide 'lrpg-mode)

