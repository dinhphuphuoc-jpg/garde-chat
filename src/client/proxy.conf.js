const PROXY_CONFIG = [
    {
        context: [
            "/action",
            // "/sessiondata/test",
            "/bots",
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
            "/chat",
            "/signin",
            "/signup",
            "/refreshToken",
            "/changePassword",
            "/system",
        ],
        target: "http://localhost:8080/ubot/",
        secure: false
    }
];

module.exports = PROXY_CONFIG;
