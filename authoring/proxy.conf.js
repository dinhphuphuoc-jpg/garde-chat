const PROXY_CONFIG = [
    {
        context: [
            "/action",
            // "/sessiondata/test",
            "/bots",
            "/llm-models",
            // "/sessiondata",
            "/coordinator",
            "/coordinator/registerSession",
            "/coordinator/launch",
            "/callback",
            "/greet",
            "/greet/user",
            "/greet/admin",
            "/greet/userOrAdmin",
            "/greet/anonymous",
            "/media",
            "/user",
            "/user/",
            "/chat",
            "/signin",
            "/signup",
          "/refreshToken",
          "/refreshToken/",
          "/logout",
          "/logout/",
            "/videoViewingLog/event",
            "/changePassword",
            "/system",
        ],
        target: "http://localhost:8080/ubot/",
        secure: false
    }
];

module.exports = PROXY_CONFIG;
