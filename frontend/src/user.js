import axios from "axios";

export default class User {

    name = "";
    authenticated = false;
    axios = null;

    constructor() {
        const token = sessionStorage.getItem("token");

        this.name = sessionStorage.getItem("username") || "";
        this.authenticated = !!token;

        this.initAxios(token || "");
    }

    initAxios(token = "") {
        let headers = {
            "Content-Type": "application/json"
        };

        if (token !== "") {
            headers["Authorization"] = "Bearer " + token;
        }

        this.axios = axios.create({
            baseURL: "http://localhost:8081/",
            timeout: 5000,
            headers: headers
        });
    }

    async login(name, password) {
        this.logout();

        try {
            const params = new URLSearchParams();
            params.append("username", name);
            params.append("password", password);

            const response = await this.axios.post(
                "auth/login", params,
                {
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    }
                }
            );

            this.name = name;
            this.authenticated = true;
            sessionStorage.setItem("token", response.data);
            sessionStorage.setItem("username", name);

            this.initAxios(response.data);

            return true;

        } catch (error) {
            return false;
        }
    }

    logout() {
        sessionStorage.removeItem("token");
        sessionStorage.removeItem("username");

        this.name = "";
        this.authenticated = false;
        this.initAxios();
    }

    async whoami() {
        const response = await this.axios.get("auth/me");
        return response.data;
    }
}