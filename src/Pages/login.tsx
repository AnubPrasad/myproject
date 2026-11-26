import { type FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { login } from "../../services/authApi";

function Login() {

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");

    const navigate = useNavigate();

    const handleSubmit = async (
        e: FormEvent<HTMLFormElement>
    ) => {

        e.preventDefault();

        try {

            const response = await login({
                email,
                password,
            });

            localStorage.setItem(
                "token",
                response.token
            );

            localStorage.setItem(
                "user",
                JSON.stringify(response)
            );
            console.log("Login successful:", response);

            navigate("/home");

        } catch (error) {

            console.error(error);

            alert("Invalid email or password");
        }
    };

    return (

        <div className="container-fluid min-vh-100 d-flex align-items-center justify-content-center bg-light">

            <div
                className="card shadow-sm p-4"
                style={{ width: "400px" }}
            >

                <h2 className="text-center mb-2">
                    File Management System
                </h2>

                <p className="text-center text-muted mb-4">
                    Sign in to your account
                </p>

                <form onSubmit={handleSubmit}>

                    <div className="mb-3">

                        <label
                            htmlFor="email"
                            className="form-label"
                        >
                            Email
                        </label>

                        <input
                            type="email"
                            className="form-control"
                            id="email"
                            value={email}
                            onChange={(e) =>
                                setEmail(e.target.value)
                            }
                            required
                        />

                    </div>

                    <div className="mb-3">

                        <label
                            htmlFor="password"
                            className="form-label"
                        >
                            Password
                        </label>

                        <input
                            type="password"
                            className="form-control"
                            id="password"
                            value={password}
                            onChange={(e) =>
                                setPassword(e.target.value)
                            }
                            required
                        />

                    </div>

                    <div className="d-grid">

                        <button
                            type="submit"
                            className="btn btn-primary"
                        >
                            Login
                        </button>

                    </div>

                </form>

                <p className="text-center mt-3 mb-0">

                    Don't have an account?{" "}

                    <Link to="/register">
                        Create account
                    </Link>

                </p>

            </div>

        </div>
    );
}

export default Login;